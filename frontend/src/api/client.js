import axios from "axios";

// REST 서버 주소 (CONVENTION 6-5: 서버 주소를 코드에 직접 쓰지 않고 여기서만 만든다)
// - 개발: Vite(5173)로 열었으면 같은 PC(호스트)의 백엔드 80 포트로 요청
//   → localhost로 열면 http://localhost, 팀원이 IP로 열면 http://10.5.4.15 처럼 그 IP로 요청
// - 배포: 페이지를 연 주소(호스트·포트)를 그대로 사용
const apiBaseUrl = () => {
    const { protocol, hostname, port } = window.location;
    const host = hostname || "localhost";
    const apiPort = port === "5173" ? "" : (port ? `:${port}` : "");
    return `${protocol}//${host}${apiPort}`;
};

const Client = axios.create({
    baseURL: apiBaseUrl()
});

Client.interceptors.request.use((config) => {
    const token = sessionStorage.getItem("token");
    if (token) config.headers.Authorization = `Bearer ${token}`;
    return config;
});

// 기술적/내부 시스템 오류 단어 감지 정규식 (DB, SQL, 서버 내부 스택트레이스, HTTP 에러코드 등)
const TECHNICAL_ERROR_REGEX = /(sql|jdbc|oracle|database|datasource|poolable|driver|socket|packet|nullpointer|exception|failed with status code|network error|econnrefused|internal server error|ora-\d{4,5}|syntax error|query|cannot create|communications link failure|broken pipe)/i;

/**
 * 원시 에러 메시지를 사용자가 읽기 좋은 친절하고 정제된 메시지로 변환합니다.
 */
export const sanitizeErrorMessage = (status, rawMsg) => {
    if (!rawMsg || typeof rawMsg !== 'string') {
        if (!status) return '서버와의 연결이 일시적으로 원활하지 않습니다. 잠시 후 다시 시도해 주세요.';
        if (status >= 500) return '데이터베이스 또는 서버와의 연결이 원활하지 않습니다. 잠시 후 다시 시도해 주세요.';
        if (status === 404) return '요청하신 대상을 찾을 수 없습니다.';
        if (status === 403) return '해당 작업에 대한 권한이 없습니다.';
        if (status === 401) return '로그인이 필요하거나 인증이 만료되었습니다.';
        return '요청을 처리하는 중 오류가 발생했습니다. 잠시 후 다시 시도해 주세요.';
    }

    const trimmed = rawMsg.trim();

    // HTML 태그(스프링/톰캣 기본 오류 페이지 등)이거나 시스템/DB 기술 예외 문구가 포함된 경우
    if (
        trimmed.startsWith('<!DOCTYPE') ||
        trimmed.startsWith('<html') ||
        TECHNICAL_ERROR_REGEX.test(trimmed)
    ) {
        if (!status || status === 0) {
            return '서버에 연결할 수 없습니다. 네트워크 상태를 확인하거나 잠시 후 다시 시도해 주세요.';
        }
        if (status === 401) {
            return '로그인이 필요하거나 인증이 만료되었습니다.';
        }
        if (status === 403) {
            return '해당 작업에 대한 권한이 없거나 제한된 계정입니다.';
        }
        if (status >= 500) {
            return '데이터베이스 또는 서버와의 연결이 일시적으로 원활하지 않습니다. 잠시 후 다시 시도해 주세요.';
        }
        return '서비스 이용 중 일시적인 문제가 발생했습니다. 잠시 후 다시 시도해 주세요.';
    }

    return trimmed;
};

// 전역 응답 에러 인터셉터 등록: 어떤 API 요청에서든 내부 오류 메시지가 사용자에게 그대로 노출되지 않도록 방어
Client.interceptors.response.use(
    (response) => response,
    (error) => {
        const status = error.response?.status;
        let originalMsg = '';

        if (error.response?.data) {
            if (typeof error.response.data === 'string') {
                originalMsg = error.response.data;
            } else if (typeof error.response.data.message === 'string') {
                originalMsg = error.response.data.message;
            } else if (typeof error.response.data.error === 'string') {
                originalMsg = error.response.data.error;
            }
        }

        const safeMsg = sanitizeErrorMessage(status, originalMsg || error.message);

        // error 객체 속성들을 친절한 메시지로 일괄 덮어쓰기
        error.message = safeMsg;

        if (error.response) {
            if (typeof error.response.data === 'string') {
                error.response.data = safeMsg;
            } else if (error.response.data && typeof error.response.data === 'object') {
                error.response.data.message = safeMsg;
            } else {
                error.response.data = { message: safeMsg };
            }
        }

        return Promise.reject(error);
    }
);

export default Client;
