package com.example.petcaring.user.config;

import com.example.petcaring.user.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.web.filter.ForwardedHeaderFilter;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final CustomUserDetailsService customUserDetailsService;
    private final CustomAccessDeniedHandler customAccessDeniedHandler;
    @Autowired
    private CustomLoginSuccessHandler customLoginSuccessHandler;

    @Autowired
    public SecurityConfig(@Lazy CustomUserDetailsService customUserDetailsService, CustomAccessDeniedHandler customAccessDeniedHandler) {
        this.customUserDetailsService = customUserDetailsService;
        this.customAccessDeniedHandler = customAccessDeniedHandler;
    }
    @Bean
    public BCryptPasswordEncoder bcryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, @Lazy CustomUserDetailsService customUserDetailsService) throws Exception {
        http.csrf(csrf -> csrf.disable()) // CSRF 보호 비활성화
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/css/**", "/js/**", "/img/**").permitAll()  // static 파일 접근 허용
                    .requestMatchers("/users/login","/users/sign_up").permitAll()
                    .requestMatchers("/api/question/**", "/api/question/my", "/html/mypage/mypage.html", "/api/pet",
                            "/api/question/*/answer", "/api/question/*/answer/*").hasAnyRole("USER","ADMIN") // 다른 페이지는 ROLE_USER 권한이 있어야 접근 가능
                    .requestMatchers("/actuator/**").permitAll()
                    .anyRequest().permitAll()
            )
            .exceptionHandling(exception -> exception
                    .accessDeniedHandler(customAccessDeniedHandler) // 403 발생 시 이전 페이지로 리디렉트
            )
            .formLogin(formLogin -> formLogin
                    .loginPage("/users/login") // 로그인 페이지 URL
                    .loginProcessingUrl("/users/login") // 로그인 처리 URL
                    .successHandler(customLoginSuccessHandler)
                    .permitAll() // 로그인 페이지는 누구나 접근 가능
            )
            .logout(logout -> logout
                    .logoutUrl("/logout")  // 클라이언트가 호출할 로그아웃 URL
                    .logoutSuccessUrl("https://petcaring.site/main")  // 로그아웃 후 리다이렉트할 URL
                    .invalidateHttpSession(true)       // 세션 무효화
                    .deleteCookies("JSESSIONID")       // 쿠키 삭제
            )
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                    .sessionFixation().migrateSession() // 세션 고정 보호
                    .maximumSessions(1) // 최대 동시 로그인 수 (1로 설정)
                    .expiredUrl("/users/login?expired")) // 세션 만료 시 이동할 URL
            .userDetailsService(customUserDetailsService); // 설정 확인
        return http.build();
    }
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(customUserDetailsService); // 명시적으로 등록
        provider.setPasswordEncoder(new BCryptPasswordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder authenticationManagerBuilder =
                http.getSharedObject(AuthenticationManagerBuilder.class);

        authenticationManagerBuilder.userDetailsService(customUserDetailsService)
                .passwordEncoder(bcryptPasswordEncoder());

        return authenticationManagerBuilder.build();
    }

    @Bean
    public ForwardedHeaderFilter forwardedHeaderFilter() {
        return new ForwardedHeaderFilter();
    }
}


