
package br.ufrn.imd.gestao_vagas.security;

import br.ufrn.imd.gestao_vagas.providers.JWTCandidateProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Locale;

@Component
public class SecurityCandidateFilter extends OncePerRequestFilter {

    @Autowired
    private JWTCandidateProvider jwtCandidateProvider;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        System.out.println("FILTRO DE CANDIDATO EXECUTADO!");
        System.out.println("URL: " + request.getRequestURI());

        String header = request.getHeader("Authorization");

        System.out.println("HEADER: " + header);

        if (request.getRequestURI().startsWith("/candidate")) {

            if (header == null || !header.startsWith("Bearer ")) {
                System.out.println("Token não enviado.");
                filterChain.doFilter(request, response);
                return;
            }

            var token = jwtCandidateProvider.validateToken(header);

            if (token == null) {
                System.out.println("Token inválido!");

                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("text/plain");
                response.getWriter().write("Token inválido");
                return;
            }

            String candidateId = token.getSubject();

            System.out.println("CANDIDATO ID: " + candidateId);

            request.setAttribute("candidate_id", candidateId);

            var roles = token.getClaim("roles").asList(String.class);

            if (roles == null) {
                roles = Collections.emptyList();
            }

            var grants = roles.stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toString().toUpperCase()))
                    .toList();

            var auth = new UsernamePasswordAuthenticationToken(
                    candidateId,
                    null,
                    grants
            );

            SecurityContextHolder.getContext().setAuthentication(auth);

            System.out.println("CANDIDATO AUTENTICADO!");
        }

        filterChain.doFilter(request, response);
    }
}
