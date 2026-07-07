package com.alumni.system.config;

import com.alumni.system.security.CustomUserDetailsService;
import com.alumni.system.security.jwt.JwtAccessDeniedHandler;
import com.alumni.system.security.jwt.JwtAuthenticationEntryPoint;
import com.alumni.system.security.jwt.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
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
import java.util.List;

/**
 * Central security configuration.
 * <p>
 * Key decisions, documented inline because they're easy to "fix" incorrectly
 * later without this context:
 * <ul>
 *   <li>Stateless sessions (SessionCreationPolicy.STATELESS) — we rely
 *       entirely on JWTs, not server-side session storage, so the app can
 *       scale horizontally without sticky sessions.</li>
 *   <li>CSRF is disabled — CSRF protection matters for cookie-based session
 *       auth; it's not applicable to a stateless, header-based JWT API.</li>
 *   <li>BCrypt strength 10 — the default and a reasonable balance of
 *       security vs. login latency; raise only if you have profiled the
 *       impact on login throughput.</li>
 * </ul>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final JwtAccessDeniedHandler jwtAccessDeniedHandler;

    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager() {
        return new org.springframework.security.authentication.ProviderManager(authenticationProvider());
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(exception -> exception
                    .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                    .accessDeniedHandler(jwtAccessDeniedHandler))
            .authorizeHttpRequests(auth -> auth
                    // Public auth endpoints
                    .requestMatchers(
                            "/auth/register",
                            "/auth/login",
                            "/auth/forgot-password",
                            "/auth/reset-password",
                            "/auth/verify-email",
                            "/auth/refresh-token"
                    ).permitAll()
                    // Publicly browsable read-only content
                    .requestMatchers("/public/**").permitAll()
                    // Only profile pictures and event banners are meant to be
                    // publicly viewable, like any social/professional photo
                    // or marketing image. Resumes are personal documents
                    // (often containing address/phone/DOB) and must NOT be
                    // covered by this rule — they fall through to
                    // .anyRequest().authenticated() below instead, so at
                    // least a valid login is required to fetch one. A fully
                    // correct design would gate resume access to only the
                    // job poster/admin reviewing that specific application,
                    // which would require a dedicated authenticated download
                    // endpoint rather than static file serving — flagged
                    // here as a follow-up, not yet implemented.
                    .requestMatchers("/uploads/profile-pictures/**").permitAll()
                    .requestMatchers("/uploads/event-banners/**").permitAll()
                    // Swagger/health if added later
                    .requestMatchers("/actuator/health").permitAll()
                    // Role-scoped API areas — fine-grained checks also applied
                    // via @PreAuthorize at the controller/method level.
                    .requestMatchers("/admin/**").hasRole("ADMIN")
                    .requestMatchers("/student/**").hasAnyRole("STUDENT", "ADMIN")
                    .requestMatchers("/alumni/**").hasAnyRole("ALUMNI", "ADMIN")
                    // Everything else just requires a valid, authenticated session
                    .anyRequest().authenticated()
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList(allowedOrigins.split(",")));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        configuration.setExposedHeaders(List.of("Authorization"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
