package br.ufrn.imd.gestao_vagas.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Limita tentativas de login por IP. Vale para uma unica instancia da aplicacao. */
@Component
public class LoginRateLimitFilter extends OncePerRequestFilter {

    private static final Set<String> LOGIN_PATHS = Set.of(
            "/candidate/auth", "/candidate/signIn", "/company/auth", "/company/signIn");
    private static final long WINDOW_MILLIS = 60_000;

    private record Window(long start, int count) {
    }

    private final Map<String, Window> attempts = new ConcurrentHashMap<>();
    private final int maxAttempts;

    public LoginRateLimitFilter(@Value("${security.login.max-attempts:10}") int maxAttempts) {
        this.maxAttempts = maxAttempts;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !"POST".equals(request.getMethod()) || !LOGIN_PATHS.contains(request.getRequestURI());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        long now = System.currentTimeMillis();
        attempts.values().removeIf(w -> now - w.start() >= WINDOW_MILLIS);

        var window = attempts.merge(request.getRemoteAddr(), new Window(now, 1),
                (old, fresh) -> new Window(old.start(), old.count() + 1));

        if (window.count() > maxAttempts) {
            response.setStatus(429);
            response.setHeader("Retry-After", "60");
            response.setContentType("text/plain;charset=UTF-8");
            response.getWriter().write("Muitas tentativas de login. Aguarde um minuto.");
            return;
        }
        filterChain.doFilter(request, response);
    }
}
