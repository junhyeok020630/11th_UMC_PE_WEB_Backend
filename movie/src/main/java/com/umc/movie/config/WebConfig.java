// src/main/java/com/umc/movie/config/WebConfig.java (5주차에 만든 파일에 이어서 작성합니다)
package com.umc.movie.config;

import com.umc.movie.interceptor.AuthInterceptor;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    @Value("${frontend.origin:}")
    private String frontendOrigin;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        List<String> allowedOrigins = new ArrayList<>(List.of(
                "http://localhost:5173",
                "http://localhost:3000",
                "http://127.0.0.1:3000"
        ));
        if (StringUtils.hasText(frontendOrigin)) {
            allowedOrigins.add(frontendOrigin.strip());
        }

        registry.addMapping("/**")
                .allowedOrigins(allowedOrigins.toArray(String[]::new))
                .allowedMethods("GET", "POST", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                // 일단 모든 경로를 잠그고
                .addPathPatterns("/**")
                // 로그인 없이도 써야 하는 경로만 예외로 열어줍니다
                .excludePathPatterns(
                        "/health", // ALB 헬스 체크
                        "/auth/**", // 로그인
                        "/members", // 회원가입 (POST /members)
                        "/members/nickname/**", // 닉네임 중복 체크
                        "/members/email/**", // 이메일 중복 체크
                        "/members/*/ratings", // 유저별 평점 조회 (누구나 볼 수 있는 목록)
                        "/error", // 스프링이 내부적으로 쓰는 경로
                        "/swagger-ui.html", // Swagger UI로 보내주는 주소
                        "/swagger-ui/**", // Swagger UI 화면
                        "/v3/api-docs/**" // Swagger UI가 읽어가는 API 문서(JSON)
                );
    }
}
