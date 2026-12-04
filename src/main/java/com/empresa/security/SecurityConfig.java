package com.empresa.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.Customizer;

import jakarta.servlet.DispatcherType;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    private final UserDetailsService userDetailsService;
    private final JwtEntryPoint jwtEntryPoint;
    private final JwtProvider jwtProvider;

    public SecurityConfig(
            UserDetailsService userDetailsService,
            JwtEntryPoint jwtEntryPoint,
            JwtProvider jwtProvider) {

        this.userDetailsService = userDetailsService;
        this.jwtEntryPoint = jwtEntryPoint;
        this.jwtProvider = jwtProvider;
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(@Value("${app.frontend-origin}") String origin) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(origin));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    JwtTokenFilter jwtTokenFilter() {

        return new JwtTokenFilter(
                jwtProvider,
                userDetailsService);
    }

    @Bean
    PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    @Bean
    DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider authProvider =
                new DaoAuthenticationProvider(userDetailsService);

        authProvider.setPasswordEncoder(passwordEncoder());

        return authProvider;
    }

    @Bean
    AuthenticationManager authenticationManager(
            AuthenticationConfiguration authConfiguration)
            throws Exception {

        return authConfiguration.getAuthenticationManager();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http)
            throws Exception {

        http.cors(Customizer.withDefaults())

                .csrf(csrf -> csrf.disable())

                .exceptionHandling(exp ->
                        exp.authenticationEntryPoint(jwtEntryPoint))

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(DispatcherType.ERROR)
                        .permitAll()

                        // ACCESO PÚBLICO
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/health").permitAll()

                        .requestMatchers("/api/auth/**")
                        .permitAll()

                        .requestMatchers("/api/ubigeo/**")
                        .permitAll()

                        // USUARIOS

                        .requestMatchers(
                                "/api/usuario",
                                "/api/usuario/**")
                        .hasAuthority("ADMIN")

                        // REPORTES

                        .requestMatchers(
                                "/api/reporte",
                                "/api/reporte/**")
                        .hasAnyAuthority("ADMIN", "JEFE")
                        // PORTAL PROPIETARIO
                        .requestMatchers("/api/portal/misInmuebles")
                        .hasAuthority("PROPIETARIO")

                        // PORTALES PERSONALES
                        .requestMatchers("/api/portal/**")
                        .hasAnyAuthority("PROPIETARIO", "INQUILINO")

                        // MÓDULOS ADMINISTRATIVOS

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/propietario/**",
                                "/api/inquilino/**")
                        .hasAnyAuthority("ADMIN", "JEFE")
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/tipoInmueble/**"
                        ).hasAnyAuthority("ADMIN", "JEFE")
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/inmueble/**"
                        ).hasAnyAuthority("ADMIN", "JEFE")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/inmueble/**"
                        ).hasAnyAuthority("ADMIN", "JEFE")
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/contrato/**"
                        ).hasAnyAuthority("ADMIN", "JEFE")
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/pago/**"
                        ).hasAnyAuthority("ADMIN", "JEFE")

                        // HU08: solo ADMIN y JEFE registran contratos,
                        // inmuebles y tipos de inmueble (ASISTENTE solo consulta)
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/contrato",
                                "/api/inmueble",
                                "/api/tipoInmueble"
                        ).hasAnyAuthority("ADMIN", "JEFE")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/propietario/**",
                                "/api/inquilino/**")
                        .hasAnyAuthority("ADMIN", "JEFE").requestMatchers(
                                "/api/propietario",
                                "/api/propietario/**",
                                "/api/inquilino",
                                "/api/inquilino/**",
                                "/api/tipoInmueble",
                                "/api/tipoInmueble/**",
                                "/api/inmueble",
                                "/api/inmueble/**",
                                "/api/contrato",
                                "/api/contrato/**",
                                "/api/cuota",
                                "/api/cuota/**",
                                "/api/pago",
                                "/api/pago/**",
                                "/api/dashboard/**",
                                "/api/ia/**")
                        .hasAnyAuthority(
                                "ADMIN",
                                "JEFE",
                                "ASISTENTE")

                        // DENEGAR ENDPOINTS NO CONFIGURADOS

                        .anyRequest().denyAll()
                );

        http.authenticationProvider(authenticationProvider());

        http.addFilterBefore(
                jwtTokenFilter(),
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}