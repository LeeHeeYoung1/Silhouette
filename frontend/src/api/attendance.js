import Client from './client';

// 내 회원 번호 조회 (하위 호환성 유지)
export const getMyMemberSeq = () => Client.get('/api/chat/member-seq');

// 이번 주 출석 현황 (JWT 토큰 기준)
export const getWeeklyAttendance = () =>
  Client.get('/api/attendance/weekly');

// 오늘 출석체크 (JWT 토큰 기준)
export const checkInAttendance = () =>
  Client.post('/api/attendance/check');
