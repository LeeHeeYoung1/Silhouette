import Client from './client';

// 이상형 매칭 신청 → { status: 'MATCHED' | 'WAITING', partnerSeq, idealMatchingSeq, chatRoomSeq, score }
// MATCHED면 채팅방이 이미 만들어져 있음 → /chatting/{chatRoomSeq}로 이동
export const startIdealMatch = () => Client.post('/matching/ideal/start');

// 매칭 상태 확인 (대기 중일 때 주기적으로 호출) → status: 'WAITING' | 'MATCHED' | 'IDLE'(대기열에 없음)
//   | 'NO_TICKET'(대기 중 매칭권이 없어져 대기 종료)
// 매칭 신청 시 매칭권이 없으면 402
export const getIdealMatchStatus = () => Client.get('/matching/ideal/status');

// 잔여 매칭권 → { dailyLimit, dailyUsed, dailyRemaining, paidTickets }
// 하루 무료 3회(0시 초기화) + 구매 매칭권, 매칭이 성사될 때 무료부터 차감
export const getIdealTicket = () => Client.get('/matching/ideal/ticket');

// 대기 취소
export const cancelIdealMatch = () => Client.post('/matching/ideal/cancel');

// 매칭으로 연결된 채팅방의 상대 프로필 (채팅창 사이드 표시용)
// 이상형 매칭 방(IDEAL), 블라인드에서 둘 다 GO한 방(BLIND)만 조회 가능, 그 외 404
// → { roomType, nickname, age, mbti, job, introduction, hobby }
export const getIdealPartner = (chatRoomSeq) => Client.get(`/matching/ideal/room/${chatRoomSeq}/partner`);

// 내 주변 추천 (최대 10명, 같은 시·군·구 → 같은 시·도 순, 호출할 때마다 랜덤)
// → { myRegion: '서울 강남구' | null, members: [{ memberSeq, nickname, age, region, nearRank, introduction, mbti, job }] }
export const getNearbyMembers = () => Client.get('/matching/nearby');