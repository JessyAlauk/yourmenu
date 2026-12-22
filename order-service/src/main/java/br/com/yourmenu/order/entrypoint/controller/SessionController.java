package br.com.yourmenu.order.entrypoint.controller;

import br.com.yourmenu.order.config.SecurityConfiguration;
import br.com.yourmenu.order.config.SecurityConfiguration.StaffIdentity;
import br.com.yourmenu.order.core.domain.Establishment;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore.CustomerSession;
import br.com.yourmenu.order.entrypoint.controller.dto.responses.ErrorResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/establishments/{slug}")
public class SessionController {
    private final TemporaryServiceStore store;
    private final PasswordEncoder encoder;
    private final HttpSessionSecurityContextRepository sessions;
    private final String dummyPassword;

    public SessionController(TemporaryServiceStore store, PasswordEncoder encoder,
                             HttpSessionSecurityContextRepository sessions) {
        this.store = store;
        this.encoder = encoder;
        this.sessions = sessions;
        this.dummyPassword = encoder.encode(UUID.randomUUID().toString());
    }

    @GetMapping("/csrf")
    @Operation(summary = "Materializa um token CSRF para as próximas mutações")
    public ResponseEntity<Void> csrf(CsrfToken token) {
        token.getToken();
        return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
    }

    @GetMapping("/session")
    @Operation(summary = "Retorna o perfil da sessão corrente neste estabelecimento")
    public Session session(@RequestAttribute Establishment establishment, Authentication auth) {
        if (auth.getPrincipal() instanceof CustomerSession customer) {
            return new Session("CUSTOMER", establishment.slug(), customer.tabId(), customer.tabNumber(), customer.occupancyId());
        }
        var role = auth.getAuthorities().iterator().next().getAuthority().substring("ROLE_".length());
        return new Session(role, establishment.slug(), null, null, null);
    }

    @PostMapping(value = "/login", consumes = "application/x-www-form-urlencoded")
    @Operation(summary = "Autentica a equipe neste estabelecimento")
    public ResponseEntity<?> login(@RequestAttribute Establishment establishment,
                                   @RequestParam String username, @RequestParam String password,
                                   HttpServletRequest request, HttpServletResponse response) {
        var account = store.staff(establishment.establishmentId(), username);
        boolean matches = encoder.matches(password, account.map(TemporaryServiceStore.Staff::passwordHash)
                .orElse(dummyPassword));
        if (account.isEmpty() || !matches) {
            return ResponseEntity.status(401).body(new ErrorResponseDTO("AUTHENTICATION_REQUIRED", "Invalid staff credentials"));
        }
        var staff = account.orElseThrow();
        request.getSession(true);
        request.changeSessionId();
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                new StaffIdentity(staff.username(), staff.establishmentId()), null,
                AuthorityUtils.createAuthorityList("ROLE_" + staff.role())));
        sessions.saveContext(context, request, response);
        rotateCsrf(request, response);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/logout")
    @Operation(summary = "Revoga somente a identidade selecionada no estabelecimento atual")
    public ResponseEntity<Void> logout(@RequestAttribute Establishment establishment, Authentication auth,
                                       HttpServletRequest request, HttpServletResponse response) {
        if (auth.getPrincipal() instanceof CustomerSession customer) {
            store.revokeSession(establishment.establishmentId(), customer.sessionId());
            response.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from(SecurityConfiguration.customerCookie(establishment), "")
                    .path("/").httpOnly(true).sameSite("Lax").maxAge(0).build().toString());
        } else {
            var session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
        }
        rotateCsrf(request, response);
        return ResponseEntity.noContent().build();
    }

    private void rotateCsrf(HttpServletRequest request, HttpServletResponse response) {
        CookieCsrfTokenRepository.withHttpOnlyFalse().saveToken(null, request, response);
    }

    public record Session(String role, String slug, UUID tabId, Long tabNumber, UUID occupancyId) {}
}
