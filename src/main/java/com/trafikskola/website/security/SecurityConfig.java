package com.trafikskola.website.security;

import com.trafikskola.website.service.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    private final UserService userDetailsService;
    private final JwtFilter jwtFilter;

    public SecurityConfig(UserService userDetailsService, JwtFilter jwtFilter) {
        this.userDetailsService = userDetailsService;
        this.jwtFilter = jwtFilter;
    }

    // 1️⃣ Password encoder
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 2️⃣ Authentication provider
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // 3️⃣ Authentication manager
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:3000"));
        config.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }


    // 4️⃣ Security filter chain
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints
                        .requestMatchers("/api/users/login", "/api/users/register").permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/courses").permitAll() // public view of courses

                        // Course management (ADMIN only)
                        .requestMatchers(HttpMethod.POST, "/api/courses").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/courses/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/courses/**").hasRole("ADMIN")
                        .requestMatchers("api/admin").hasRole("ADMIN")
                        .requestMatchers("api/admin/**").hasRole("ADMIN")
                        .requestMatchers("api/bookings").hasRole("ADMIN")
                        .requestMatchers( "/api/admin/slots").hasRole("ADMIN")
                        .requestMatchers( "/api/admin/slots/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/slots").hasAnyRole("ADMIN","STUDENT")
                        .requestMatchers(HttpMethod.POST, "/api/slots/book/**").hasRole("STUDENT")

                        .requestMatchers(HttpMethod.GET, "/api/slots").hasAnyRole("STUDENT", "ADMIN")
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")


                        // Booking endpoints
                        .requestMatchers( HttpMethod.GET,"/api/courses/*/slots").hasRole("STUDENT") // Admin sees all bookings
                        .requestMatchers(HttpMethod.GET, "/api/bookings/my").hasRole( "STUDENT") // Student sees own bookings
                        .requestMatchers(HttpMethod.DELETE, "/api/bookings/**").hasRole( "STUDENT")
                        .requestMatchers(HttpMethod.GET, "/api/admin/slots").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.POST, "/api/slots/book/**").hasRole("STUDENT") // Students book slot

                        .requestMatchers(HttpMethod.GET,"/api/bookings/admin").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/bookings/**").hasRole("ADMIN")



                        // All other requests require authentication
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);


        return http.build();
    }


}

