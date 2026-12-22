package br.com.yourmenu.kitchen.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Configuration(proxyBeanMethods = false)
public class KitchenSecurityConfiguration {
    @Bean
    SecurityFilterChain kitchenSecurity(HttpSecurity http, Environment environment,
                                       @Value("${kitchen.bearer}") String bearer) {
        if (bearer.isBlank()) {
            throw new IllegalArgumentException("KITCHEN_SERVICE_BEARER must be configured");
        }
        byte[] expected = ("Bearer " + bearer).getBytes(StandardCharsets.UTF_8);
        var authenticateService = new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
                    throws ServletException, IOException {
                var offered = request.getHeader("Authorization");
                if (offered != null && MessageDigest.isEqual(expected, offered.getBytes(StandardCharsets.UTF_8))) {
                    SecurityContextHolder.getContext().setAuthentication(
                            UsernamePasswordAuthenticationToken.authenticated("order-service", null,
                                    AuthorityUtils.createAuthorityList("ROLE_ORDER_SERVICE")));
                }
                chain.doFilter(request, response);
            }
        };
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)
                .sessionManagement(config -> config.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(config -> config.authenticationEntryPoint((request, response, failure) ->
                        response.sendError(401)))
                .authorizeHttpRequests(authorize -> {
                    if (environment.acceptsProfiles(Profiles.of("api-docs"))) {
                        authorize.requestMatchers(HttpMethod.GET, "/swagger-ui.html", "/swagger-ui/**",
                                "/v3/api-docs", "/v3/api-docs/**").permitAll();
                    }
                    authorize.requestMatchers("/internal/establishments/*/kitchen/orders", "/internal/establishments/*/kitchen/orders/**")
                            .hasRole("ORDER_SERVICE").anyRequest().denyAll();
                })
                .addFilterBefore(authenticateService, AnonymousAuthenticationFilter.class)
                .build();
    }
}
