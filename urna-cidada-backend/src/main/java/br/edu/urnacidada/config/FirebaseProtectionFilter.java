package br.edu.urnacidada.config;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.oauth2.jwt.*;

/** Participantes sem cadastro: App Check protege gravações. Administração exige token Firebase e claim admin. */
@Component
public class FirebaseProtectionFilter extends OncePerRequestFilter {
    private final ObjectProvider<FirebaseApp> apps;
    private final boolean appCheckRequired;
    @Value("${app.firebase.project-number:}") private String projectNumber = "";
    private volatile NimbusJwtDecoder appCheckDecoder;
    public FirebaseProtectionFilter(ObjectProvider<FirebaseApp> apps, @Value("${app.firebase.app-check-required:true}") boolean required) {
        this.apps = apps; this.appCheckRequired = required;
    }
    @Override protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws ServletException, IOException {
        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (path.startsWith("/api/admin/") && !req.getMethod().equals("OPTIONS")) {
            String authorization = req.getHeader("Authorization");
            if (authorization == null || !authorization.startsWith("Bearer ")) { reject(res, 401); return; }
            try {
                var token = FirebaseAuth.getInstance(apps.getObject()).verifyIdToken(authorization.substring(7), true);
                if (!Boolean.TRUE.equals(token.getClaims().get("admin"))) { reject(res, 403); return; }
                SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                        token.getUid(), null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
            } catch (Exception e) { reject(res, 401); return; }
        }
        if (path.equals("/api/votacoes/finalizar") && req.getMethod().equals("POST") && appCheckRequired) {
            String token = req.getHeader("X-Firebase-AppCheck");
            if (token == null || token.isBlank()) { reject(res, 403); return; }
            try {
                if (!projectNumber.matches("[0-9]+")) throw new IllegalStateException("Número do projeto obrigatório para App Check.");
                var jwt = decoder().decode(token);
                if (!jwt.getAudience().contains("projects/" + projectNumber) || jwt.getSubject() == null
                        || jwt.getExpiresAt() == null) throw new IllegalArgumentException("App Check inválido.");
            }
            catch (Exception e) { reject(res, 403); return; }
        }
        chain.doFilter(req, res);
    }
    private synchronized NimbusJwtDecoder decoder() {
        if (appCheckDecoder == null) {
            appCheckDecoder = NimbusJwtDecoder.withJwkSetUri("https://firebaseappcheck.googleapis.com/v1/jwks").build();
            appCheckDecoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("https://firebaseappcheck.googleapis.com/" + projectNumber));
        }
        return appCheckDecoder;
    }
    private void reject(HttpServletResponse response, int status) throws IOException {
        response.setStatus(status); response.setContentType("application/json");
        response.getWriter().write("{\"ok\":false,\"erro\":\"Acesso não autorizado.\"}");
    }
}