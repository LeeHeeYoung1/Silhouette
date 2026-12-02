import Client from './client';

// WebSocket(STOMP) 서버 주소 (CONVENTION 6-5: 서버 주소를 코드에 직접 쓰지 않고 여기서만 만든다)
// REST API와 같은 서버(client.js의 baseURL)로 연결한다. http → ws, https → wss
// 예) baseURL이 https://dev1.silhouette.love 이면 wsUrl('/live') → wss://dev1.silhouette.love/live
export function wsUrl(path) {
  const base = (Client.defaults.baseURL || 'http://localhost').replace(/\/+$/, '');
  return base.replace(/^http/, 'ws') + path;
}