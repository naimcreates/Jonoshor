package com.example.Jonossor.config;

import com.example.Jonossor.security.JsonAccessDeniedHandler;
import com.example.Jonossor.security.JsonAuthenticationEntryPoint;
import com.example.Jonossor.security.AuthRateLimitFilter;
import com.example.Jonossor.security.JwtAuthFilter;
import com.example.Jonossor.security.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.boot.web.servlet.FilterRegistrationBean;

@Configuration
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(CustomUserDetailsService userDetailsService,
                                                        PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    @Bean
    public FilterRegistrationBean<JwtAuthFilter> jwtFilterRegistration(JwtAuthFilter jwtAuthFilter) {
        FilterRegistrationBean<JwtAuthFilter> registration = new FilterRegistrationBean<>(jwtAuthFilter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public FilterRegistrationBean<AuthRateLimitFilter> authRateLimitFilterRegistration(
            AuthRateLimitFilter authRateLimitFilter) {
        FilterRegistrationBean<AuthRateLimitFilter> registration =
                new FilterRegistrationBean<>(authRateLimitFilter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                    JwtAuthFilter jwtAuthFilter,
                                                    AuthRateLimitFilter authRateLimitFilter,
                                                    AuthenticationManager authenticationManager,
                                                    JsonAuthenticationEntryPoint authenticationEntryPoint,
                                                    JsonAccessDeniedHandler accessDeniedHandler,
                                                    CorsConfigurationSource corsConfigurationSource) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationManager(authenticationManager)
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/issues/my").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/issues", "/api/issues/*", "/api/issues/*/timeline").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/meta/**").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/admin/issues/*/status").hasAnyRole("ADMIN", "VERIFIER")
                        // Phase 2 routes (claims, verification, evidence, sources, reports)
                        .requestMatchers(HttpMethod.GET, "/api/claims/my").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/claims", "/api/claims/*",
                                "/api/claims/*/verifications", "/api/claims/*/corrections").permitAll()
                        .requestMatchers("/api/verifier/**").hasAnyRole("VERIFIER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/evidence", "/api/evidence/*/download").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/sources").permitAll()
                        .requestMatchers(HttpMethod.GET, "/actuator/health", "/actuator/health/**").permitAll()
                        .requestMatchers("/actuator/**").hasRole("ADMIN")
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/", "/index.html", "/*.html", "/css/**", "/js/**", "/images/**",
                                "/assets/**", "/favicon.ico", "/favicon.svg").permitAll()
                        // Any other API route needs a login (public ones are matched above).
                        .requestMatchers("/api/**").authenticated()
                        // React Router paths (non-API GET) are served index.html by SpaFallbackConfig.
                        .requestMatchers(HttpMethod.GET, "/**").permitAll()
                        .anyRequest().authenticated())
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin())
                        .contentTypeOptions(contentType -> { }))
                .addFilterBefore(authRateLimitFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
