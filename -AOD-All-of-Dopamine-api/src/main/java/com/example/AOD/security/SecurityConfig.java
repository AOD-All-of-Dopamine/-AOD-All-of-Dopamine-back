package com.example.AOD.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired(required = false)
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    /** 코드에 박힌 기본 허용 오리진. 운영 도메인을 바꿀 때는 여기 대신 CORS_EXTRA_ORIGINS 로 더한다. */
    static final List<String> BASE_ORIGINS = List.of(
            "https://aod-all-of-dopamine-front-3ww3xgg0u-dfdfg42s-projects.vercel.app", // Vercel 프리뷰 주소
            "https://allofdophamin.com",  // 지금 운영 도메인
            "http://localhost:3000",     // 로컬 개발용
            "http://localhost:3001",     // 로컬 개발용
            "http://localhost:5173"      // Vite 기본 포트
    );

    /** 쉼표로 나눈 추가 오리진 — 웹의 Vercel 프록시가 Origin 헤더를 그대로 넘기므로 새 웹 도메인은 여기에 있어야 한다. */
    @Value("${app.cors.extra-origins:}")
    private String extraOrigins;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CORS 설정 활성화 (아래 corsConfigurationSource Bean 사용)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        // /api/ 및 /api/auth/ 경로는 인증 없이 모두 허용
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/works/**").permitAll() // 'works' 경로 명시적 허용
                        .requestMatchers("/api/**").permitAll() // 기타 /api/ 경로
                        .anyRequest().permitAll() // 그 외 모든 요청도 일단 허용 (보안 강화 시 수정 필요)
                );

        if (jwtAuthenticationFilter != null) {
            http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        }

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(allowedOrigins(extraOrigins));

        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(Arrays.asList("*")); // 모든 헤더 허용
        configuration.setAllowCredentials(true); // 인증 정보(쿠키, 토큰) 허용
        configuration.setMaxAge(3600L); // Pre-flight 요청 캐시 시간 (1시간)

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration); // 모든 경로에 대해 위 설정 적용
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** 기본 목록 뒤에 추가 오리진을 붙인다. 공백·빈 칸·끝 슬래시는 정리하고 중복은 한 번만. */
    static List<String> allowedOrigins(String extra) {
        Set<String> origins = new LinkedHashSet<>(BASE_ORIGINS);
        if (extra != null) {
            for (String raw : extra.split(",")) {
                String origin = raw.trim();
                while (origin.endsWith("/")) {
                    origin = origin.substring(0, origin.length() - 1);
                }
                if (!origin.isEmpty()) {
                    origins.add(origin);
                }
            }
        }
        return List.copyOf(origins);
    }
}
