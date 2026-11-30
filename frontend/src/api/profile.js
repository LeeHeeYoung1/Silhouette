import Client from './client';

// 내 프로필 전체 → { basic: { nickname, gender, age }, profile, ideal, images }
// 온보딩 전이면 404
export const getMyProfile = () => Client.get('/api/profile/me');
