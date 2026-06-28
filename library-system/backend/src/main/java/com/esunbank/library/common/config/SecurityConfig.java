package com.esunbank.library.common.config;

import com.esunbank.library.common.security.JwtAuthFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.Map;

/**
 * Spring Security 設定：
 * - 無狀態 Session（JWT）
 * - 開放 /api/auth/** 與 GET /api/books/**
 * - 其餘端點需 JWT 驗證
 * - 停用 CSRF（前後端分離，JWT 無 session 無需 CSRF 保護）
 * - 設定安全標頭（X-Content-Type-Options、CSP 等）
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final ObjectMapper  objectMapper;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter, ObjectMapper objectMapper) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.objectMapper  = objectMapper;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt 自動產生並內嵌 salt，符合「加鹽雜湊」要求
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 停用 CSRF（REST + JWT 無 session 不需要）
            .csrf(AbstractHttpConfigurer::disable)

            // 無狀態 Session（每次請求憑 JWT 驗證）
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // 端點授權規則
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/books", "/api/books/**").permitAll()
                .anyRequest().authenticated()
            )

            // 自訂 401 回應（JWT 未提供或無效）
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, e) -> {
                    response.setStatus(401);
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8");
                    String body = objectMapper.writeValueAsString(
                            Map.of("code", 401, "message", "未授權：請先登入並提供有效的 JWT Token", "data", (Object) null)
                    );
                    response.getWriter().write(body);
                })
            )

            // 安全標頭（防 XSS、MIME Sniffing）
            .headers(headers -> headers
                .contentTypeOptions(ct -> {})        // X-Content-Type-Options: nosniff
                .frameOptions(fo -> fo.deny())       // X-Frame-Options: DENY
                .xssProtection(xss -> {})            // X-XSS-Protection: 1; mode=block
                .contentSecurityPolicy(csp ->
                    csp.policyDirectives("default-src 'self'; script-src 'self'; object-src 'none'")
                )
            )

            // 在 UsernamePasswordAuthenticationFilter 之前插入 JWT 過濾器
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
