import { toast as sonnerToast } from 'sonner';

// 기술적/내부 시스템 오류 단어 감지 정규식 (DB, SQL, 서버 내부 스택트레이스, HTTP 에러코드 등)
const RAW_ERROR_PATTERN = /(sql|jdbc|oracle|database|datasource|poolable|driver|socket|packet|nullpointer|exception|failed with status code|network error|econnrefused|internal server error|ora-\d{4,5}|syntax error|query|cannot create|communications link failure|broken pipe)/i;

/**
 * 사용자에게 보여줄 에러 메시지를 안전하고 친절하게 정제
 */
export const formatErrorMessage = (msg) => {
  if (!msg) return '요청을 처리하는 중 문제가 발생했습니다. 잠시 후 다시 시도해 주세요.';
  if (typeof msg !== 'string') {
    if (msg?.message && typeof msg.message === 'string') {
      return formatErrorMessage(msg.message);
    }
    return '요청을 처리하는 중 문제가 발생했습니다. 잠시 후 다시 시도해 주세요.';
  }

  const trimmed = msg.trim();
  if (
    trimmed.startsWith('<!DOCTYPE') ||
    trimmed.startsWith('<html') ||
    RAW_ERROR_PATTERN.test(trimmed)
  ) {
    return '데이터베이스 또는 서버와의 연결이 원활하지 않습니다. 잠시 후 다시 시도해 주세요.';
  }

  return trimmed;
};

/**
 * 실루엣(SILHOUETTE) 공통 글로벌 토스트 알림 유틸
 * - toast.success('성공 메시지')
 * - toast.error('실패/오류 메시지')
 * - toast.info('안내 메시지')
 * - toast.warning('경고 메시지')
 */
export const toast = {
  success: (message, options = {}) =>
    sonnerToast.success(message, {
      duration: 2500,
      ...options
    }),

  error: (message, options = {}) =>
    sonnerToast.error(formatErrorMessage(message), {
      duration: 3500,
      ...options
    }),

  info: (message, options = {}) =>
    sonnerToast.info(message, {
      duration: 2500,
      ...options
    }),

  warning: (message, options = {}) =>
    sonnerToast.warning(message, {
      duration: 3000,
      ...options
    }),

  promise: sonnerToast.promise,
  dismiss: sonnerToast.dismiss,
  custom: sonnerToast.custom
};

// 브라우저 기본 window.alert을 Sonner 토스트로 자동 변환 (앱 전역 호환성 보장)
if (typeof window !== 'undefined' && !window.__SILHOUETTE_TOAST_INSTALLED__) {
  window.__SILHOUETTE_TOAST_INSTALLED__ = true;
  const originalAlert = window.alert;
  window.__originalAlert = originalAlert;

  window.alert = (message) => {
    if (typeof message === 'string') {
      if (
        message.includes('성공') ||
        message.includes('완료') ||
        message.includes('접수') ||
        message.includes('등록되었습니다') ||
        message.includes('수정되었습니다') ||
        message.includes('삭제되었습니다')
      ) {
        toast.success(message);
      } else if (
        message.includes('실패') ||
        message.includes('오류') ||
        message.includes('불가') ||
        message.includes('없습니다') ||
        message.includes('않습니다') ||
        message.includes('에러') ||
        message.includes('제한') ||
        message.includes('차단') ||
        RAW_ERROR_PATTERN.test(message)
      ) {
        toast.error(message);
      } else if (
        message.includes('확인') ||
        message.includes('입력') ||
        message.includes('필요') ||
        message.includes('선택') ||
        message.includes('동의') ||
        message.includes('초과')
      ) {
        toast.warning(message);
      } else {
        toast.info(message);
      }
    } else {
      toast.info(String(message));
    }
  };
}

export default toast;
