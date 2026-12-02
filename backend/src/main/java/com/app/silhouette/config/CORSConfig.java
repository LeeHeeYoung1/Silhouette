package com.app.silhouette.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CORSConfig implements WebMvcConfigurer {

   // 허용할 프론트 주소 (REST·WebSocket 공통, WebSocketConfig도 이 값을 사용)
   // 기본값: 내 PC(localhost) + 같은 네트워크의 팀원 PC(10.x, 192.168.x)에서 띄운 Vite(5173)
   // 바꾸려면 application.properties에 app.cors.allowed-origins=주소1,주소2 (쉼표로 구분, * 사용 가능)
   public static final String DEFAULT_ALLOWED_ORIGINS =
         "http://localhost:5173,http://127.0.0.1:5173,http://10.*:5173,http://192.168.*:5173";

   private final String[] allowedOrigins;

   public CORSConfig(@Value("${app.cors.allowed-origins:" + DEFAULT_ALLOWED_ORIGINS + "}") String[] allowedOrigins) {
      this.allowedOrigins = allowedOrigins;
   }

   @Override
   public void addCorsMappings(CorsRegistry registry) {
      registry.addMapping("/**")
         // allowedOrigins("*") 대신 allowedOriginPatterns로 프론트 주소를 명시 (JWT 헤더 허용을 위해 credentials 사용)
         .allowedOriginPatterns(allowedOrigins)
         .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
         .allowedHeaders("*")
         // 프론트엔드에서 JWT 헤더를 포함할 수 있도록 허용합니다. (필수)
         .allowCredentials(true);
   }
}
