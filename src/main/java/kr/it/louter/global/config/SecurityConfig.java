package kr.it.louter.global.config;

import jakarta.servlet.http.HttpServletResponse;
import kr.it.louter.domain.auth.handler.OAuth2LoginSuccessHandler;
import kr.it.louter.domain.auth.jwt.JwtFilter;
import kr.it.louter.global.exception.handler.OAuth2AuthenticationFailureHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {
    private final JwtFilter jwtFilter;
    private final OAuth2UserService<OAuth2UserRequest, OAuth2User> customOAuth2UserService;
    private final OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;
    private final OAuth2AuthenticationFailureHandler oAuth2AuthenticationFailureHandler;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
//                .cors(cors -> {}) // Spring MVC CorsConfig 참조
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(httpBasic -> httpBasic.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/favicon.ico").permitAll()
                        .requestMatchers("/auth/signup/extra",
                                "/auth/recovery-email/**").hasAnyRole("STUDENT", "MENTEE", "MENTOR", "LEADER")
                        .requestMatchers("/",
                                "/auth/**",
                                "/email/**",
                                "/oauth2/**",
                                "/login/oauth2/**",
                                "/oauth-test",
                                "/files/**").permitAll()
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/api-docs").permitAll()

                        // LEADER
                        .requestMatchers("/admin/**").hasRole("LEADER")
                        .requestMatchers(HttpMethod.POST, "/club-report/**").hasRole("LEADER")

                        // LEADER & MENTOR
                        .requestMatchers(HttpMethod.GET, "/studies").hasAnyRole("LEADER", "MENTOR")
                        .requestMatchers(HttpMethod.PUT, "/posts/{postId}/pin").hasAnyRole("LEADER", "MENTOR")
                        .requestMatchers(HttpMethod.POST, "/mentoring").hasAnyRole("LEADER", "MENTOR")
                        .requestMatchers(HttpMethod.PUT, "/mentoring/{mentoringId}").hasAnyRole("LEADER", "MENTOR")
                        .requestMatchers(HttpMethod.DELETE, "/mentoring/{mentoringId}").hasAnyRole("LEADER", "MENTOR")
                        .requestMatchers(HttpMethod.PATCH, "/mentoring/questions/{questionId}/status").hasAnyRole("LEADER", "MENTOR")
                        .requestMatchers(HttpMethod.GET, "/club-report/**").hasAnyRole("LEADER", "MENTOR")

                        // MENTEE
                        .requestMatchers(HttpMethod.POST, "/studies").hasRole("MENTEE")
                        .requestMatchers(HttpMethod.GET, "/studies/me").hasRole("MENTEE")
                        .requestMatchers(HttpMethod.PUT, "/studies/**").hasRole("MENTEE")
                        .requestMatchers(HttpMethod.DELETE, "/studies/**").hasRole("MENTEE")
                        .anyRequest().hasAnyRole("MENTEE", "MENTOR", "LEADER")
                )
                .oauth2Login(oauth2 -> oauth2
                        .userInfoEndpoint(userInfo->userInfo.userService(customOAuth2UserService)
                        )
                        .failureHandler(oAuth2AuthenticationFailureHandler)
                        .successHandler(oAuth2LoginSuccessHandler)
                )
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .exceptionHandling(ex ->
                        ex.authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType("application/json");
                            response.getWriter().write("{\"error\": \"Unauthorized\", \"message\": \"Authentication required\"}");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"success\": false, \"error_name\": \"AccessDeniedException\", \"message\": \"접근 권한이 없습니다.\"}");
                        })
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(List.of(
                "https://switch.louter.site",
                "http://localhost:5173",
                "https://api.louter.site"
        ));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
