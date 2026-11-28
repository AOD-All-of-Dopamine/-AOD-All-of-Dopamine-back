package com.example.AOD.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.SystemEnvironmentPropertySource;

class SecurityConfigCorsTest {

    @Test
    void 추가_오리진이_비어_있으면_기본_목록만_쓴다() {
        assertThat(SecurityConfig.allowedOrigins("")).containsExactlyElementsOf(SecurityConfig.BASE_ORIGINS);
        assertThat(SecurityConfig.allowedOrigins(null)).containsExactlyElementsOf(SecurityConfig.BASE_ORIGINS);
    }

    @Test
    void 쉼표로_나눈_추가_오리진을_기본_목록_뒤에_붙인다() {
        assertThat(SecurityConfig.allowedOrigins(" https://new.example , https://www.new.example ,"))
                .hasSize(SecurityConfig.BASE_ORIGINS.size() + 2)
                .endsWith("https://new.example", "https://www.new.example");
    }

    @Test
    void 기본_목록과_겹치는_오리진은_한_번만_넣는다() {
        assertThat(SecurityConfig.allowedOrigins("https://allofdophamin.com"))
                .containsExactlyElementsOf(SecurityConfig.BASE_ORIGINS);
    }

    @Test
    void 브라우저_Origin_헤더에는_끝_슬래시가_없으니_떼어_낸다() {
        assertThat(SecurityConfig.allowedOrigins("https://new.example/"))
                .contains("https://new.example")
                .doesNotContain("https://new.example/");
    }

    @Test
    void compose_의_APP_CORS_EXTRA_ORIGINS_가_프로퍼티_이름으로_풀린다() {
        // 운영·main-server 이미지에는 application.properties 가 없어서 env 이름이 곧 계약이다
        var env = new SystemEnvironmentPropertySource("env", Map.of("APP_CORS_EXTRA_ORIGINS", "https://new.example"));
        assertThat(env.getProperty("app.cors.extra-origins")).isEqualTo("https://new.example");
    }
}
