package com.app.silhouette.nearby;

import org.springframework.stereotype.Service;

@Service
public class NearbyService {

    // 한 번에 보여줄 최대 인원
    private static final int MAX_COUNT = 10;

    private final NearbyDAO dao;

    NearbyService(NearbyDAO dao) {
        this.dao = dao;
    }

    // 같은 동네(1) → 같은 지역(2) 순으로 채우고, 모자라면 다른 지역 회원(3)으로 MAX_COUNT명까지 채운다
    // 주소가 없으면 지역 비교 없이 모두 다른 지역(3)으로 추천
    public NearbyResultDTO findNearby(String loginId) {
        String myRegion = dao.selectMyRegion(loginId);
        if (myRegion != null && myRegion.isBlank()) {
            myRegion = null;
        }

        return new NearbyResultDTO(myRegion, dao.selectNearbyMembers(loginId, MAX_COUNT));
    }
}
