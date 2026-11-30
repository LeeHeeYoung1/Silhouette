package com.app.silhouette.nearby;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.*;

// 내 주변 추천: 주소가 없어도 다른 지역 회원으로 목록을 채움 (DB 없이 가짜로 대체)
class NearbyServiceTest {
    NearbyDAO dao; NearbyService service;

    @BeforeEach void setUp() {
        dao = mock(NearbyDAO.class);
        service = new NearbyService(dao);
    }

    NearbyMemberDTO member(long seq, int nearRank) {
        NearbyMemberDTO m = new NearbyMemberDTO();
        m.setMemberSeq(seq);
        m.setNearRank(nearRank);
        return m;
    }

    @Test void withRegionReturnsNearbyThenOtherRegions() {
        List<NearbyMemberDTO> list = List.of(member(2, 1), member(3, 2), member(4, 3));
        when(dao.selectMyRegion("a")).thenReturn("서울 강남구");
        when(dao.selectNearbyMembers("a", 10)).thenReturn(list);

        NearbyResultDTO result = service.findNearby("a");

        assertEquals("서울 강남구", result.getMyRegion());
        assertEquals(list, result.getMembers());
    }

    @Test void withoutAddressStillReturnsMembers() {
        List<NearbyMemberDTO> list = List.of(member(2, 3), member(3, 3));
        when(dao.selectMyRegion("a")).thenReturn(null);
        when(dao.selectNearbyMembers("a", 10)).thenReturn(list);

        NearbyResultDTO result = service.findNearby("a");

        assertNull(result.getMyRegion());
        assertEquals(2, result.getMembers().size());   // 예전에는 빈 목록
    }

    @Test void blankAddressIsTreatedAsNoRegion() {
        when(dao.selectMyRegion("a")).thenReturn(" ");
        when(dao.selectNearbyMembers("a", 10)).thenReturn(List.of(member(2, 3)));

        NearbyResultDTO result = service.findNearby("a");

        assertNull(result.getMyRegion());
        assertEquals(1, result.getMembers().size());
    }
}
