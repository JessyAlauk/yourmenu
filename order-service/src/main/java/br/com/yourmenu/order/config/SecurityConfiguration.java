package br.com.yourmenu.order.config;

import br.com.yourmenu.order.core.domain.Establishment;
import br.com.yourmenu.order.core.usecase.EstablishmentService;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.WebUtils;

import java.io.IOException;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.UUID;

@Configuration(proxyBeanMethods = false)
public class SecurityConfiguration {
    public static final String CUSTOMER_COOKIE = "YOURMENU_CUSTOMER_";
    private static final String BASE = "/establishments/{slug}";

    public static String customerCookie(Establishment establishment) {
        return CUSTOMER_COOKIE + establishment.slug();
    }

    public record StaffIdentity(String username, UUID establishmentId) implements java.security.Principal, java.io.Serializable {
        @Override public String getName() { return username; }
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    HttpSessionSecurityContextRepository staffSessions() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    SecurityFilterChain orderSecurity(HttpSecurity http, TemporaryServiceStore store, EstablishmentService establishments,
                                      Clock clock, Environment env, HttpSessionSecurityContextRepository staffSessions) {
        var pattern = PathPatternRequestMatcher.withDefaults().matcher(BASE + "/**");
        var scoped = new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
                    throws ServletException, IOException {
                var match = pattern.matcher(request);
                if (!match.isMatch()) {
                    chain.doFilter(request, response);
                    return;
                }
                var establishment = establishments.find(match.getVariables().get("slug")).orElse(null);
                if (establishment == null) {
                    writeError(response, 404, "ESTABLISHMENT_NOT_FOUND");
                    return;
                }
                request.setAttribute("establishment", establishment);
                var auth = SecurityContextHolder.getContext().getAuthentication();
                var staff = auth != null && auth.getPrincipal() instanceof StaffIdentity identity
                        && establishment.establishmentId().equals(identity.establishmentId()) ? auth : null;
                var relative = request.getRequestURI().substring(request.getContextPath().length()
                        + "/establishments/".length() + establishment.slug().length());
                boolean customer = relative.startsWith("/tabs/")
                        || relative.startsWith("/orders/") && !"PATCH".equals(request.getMethod());
                boolean session = relative.equals("/session") || relative.equals("/logout");
                boolean preferCustomer = "CUSTOMER".equals(request.getParameter("profile"));
                boolean preferStaff = "STAFF".equals(request.getParameter("profile"));
                Authentication resolved = null;
                boolean staffRoute = relative.startsWith("/admin/") || relative.startsWith("/kitchen/")
                        || relative.startsWith("/occupancies") || relative.endsWith("/status");
                if (customer || staffRoute || session) {
                    if (!customer && ((session && preferStaff) || (staff != null && !(session && preferCustomer)))) {
                        resolved = staff;
                    } else {
                        var id = readCustomerCookie(request, establishment);
                        if (id != null) {
                            resolved = store.session(establishment.establishmentId(), id, OffsetDateTime.now(clock))
                                    .map(identity -> UsernamePasswordAuthenticationToken.authenticated(identity, null,
                                            AuthorityUtils.createAuthorityList("ROLE_CUSTOMER"))).orElse(null);
                        }
                        if (resolved == null && !(session && preferCustomer)) {
                            resolved = staff;
                        }
                    }
                }
                var context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(resolved);
                SecurityContextHolder.setContext(context);
                chain.doFilter(request, response);
            }
        };
        return http.requestCache(AbstractHttpConfigurer::disable)
                .securityContext(config -> config.securityContextRepository(staffSessions).requireExplicitSave(true))
                .csrf(csrf -> csrf.spa())
                .logout(AbstractHttpConfigurer::disable)
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((request, response, failure) ->
                                writeError(response, 401, "AUTHENTICATION_REQUIRED"))
                        .accessDeniedHandler((request, response, failure) -> writeError(response, 403, "FORBIDDEN")))
                .authorizeHttpRequests(auth -> {
                    if (env.acceptsProfiles(Profiles.of("api-docs"))) {
                        auth.requestMatchers(HttpMethod.GET, "/swagger-ui.html", "/swagger-ui/**",
                                "/v3/api-docs", "/v3/api-docs/**").permitAll();
                    }
                    auth.requestMatchers(HttpMethod.GET, BASE, BASE + "/", BASE + "/csrf", BASE + "/menu-items", BASE + "/menu-settings", BASE + "/menu-media/*",
                                    BASE + "/occupancies/*/availability").permitAll()
                            .requestMatchers(HttpMethod.POST, BASE + "/login", BASE + "/occupancies/*/customers").permitAll()
                            .requestMatchers(BASE + "/session", BASE + "/logout").authenticated()
                            .requestMatchers(BASE + "/admin/**", BASE + "/occupancies", BASE + "/occupancies/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PATCH, BASE + "/orders/*/items/*/status").hasRole("KITCHEN")
                            .requestMatchers(BASE + "/kitchen/orders").hasRole("KITCHEN")
                            .requestMatchers(BASE + "/tabs/**", BASE + "/orders/**").hasRole("CUSTOMER")
                            .anyRequest().denyAll();
                }).addFilterBefore(scoped, CsrfFilter.class).build();
    }

    public static UUID readCustomerCookie(HttpServletRequest request, Establishment establishment) {
        var cookie = WebUtils.getCookie(request, customerCookie(establishment));
        if (cookie == null) {
            return null;
        }
        try {
            return UUID.fromString(cookie.getValue());
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static void writeError(HttpServletResponse response, int status, String code) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"code\":\"" + code + "\",\"message\":\"Request unavailable\"}");
    }
}
