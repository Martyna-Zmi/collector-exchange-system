package com.pjatk.apigateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        http
                // 1. Wyłączamy CSRF (To naprawia Twój problem z logowaniem)
                .csrf(csrf -> csrf.disable())

                // 2. Wyłączamy formularz logowania w Gatewayu (Gateway to nie aplikacja)
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())

                // 3. Zezwalamy na każdy request (autoryzacja jest dalej, w serwisach)
                .authorizeExchange(exchange -> exchange
                        .anyExchange().permitAll()
                );

        return http.build();
    }
}