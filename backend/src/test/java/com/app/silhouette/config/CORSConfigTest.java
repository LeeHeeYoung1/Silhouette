package com.app.silhouette.config;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;

import org.junit.jupiter.api.*;
import org.springframework.web.cors.CorsConfiguration;

// 기본 허용 주소: 내 PC와 같은 네트워크 팀원 PC의 Vite(5173)는 허용, 그 밖의 사이트는 거부
class CORSConfigTest {
    CorsConfiguration cors;

    @BeforeEach void setUp() {
        cors = new CorsConfiguration();
        cors.setAllowedOriginPatterns(Arrays.asList(CORSConfig.DEFAULT_ALLOWED_ORIGINS.split(",")));
        cors.setAllowCredentials(true);
    }

    @Test void allowsLocalAndLanVite() {
        assertNotNull(cors.checkOrigin("http://localhost:5173"));
        assertNotNull(cors.checkOrigin("http://127.0.0.1:5173"));
        assertNotNull(cors.checkOrigin("http://10.5.4.15:5173"));
        assertNotNull(cors.checkOrigin("http://192.168.0.12:5173"));
    }

    @Test void rejectsOtherOrigins() {
        assertNull(cors.checkOrigin("http://evil.example.com"));
        assertNull(cors.checkOrigin("http://10.5.4.15:8080"));     // Vite 포트가 아님
        assertNull(cors.checkOrigin("https://localhost.evil.com:5173"));
    }
}
