package br.ufrn.imd.gestao_vagas.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private SecurityCompanyFilter securityCompanyFilter;

    @Autowired
    private SecurityCandidateFilter securityCandidateFilter;

    private static final String[] PERMIT_ALL_LIST = {
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/swagger-resources/**",
            "/actuator/**",
            "/error"
    };

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        // A API usa token no header; as paginas usam sessao e precisam de CSRF
        http.csrf(csrf -> csrf
                        .ignoringRequestMatchers("/company/auth", "/candidate/auth", "/candidate/", "/company/")
                        .ignoringRequestMatchers(request -> {
                            var header = request.getHeader("Authorization");
                            return header != null && header.startsWith("Bearer ");
                        }))
                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers(
                            "/candidate/",
                            "/company/",
                            "/company/auth",
                            "/candidate/auth"
                    ).permitAll().requestMatchers(
                            // paginas web: a autenticacao e feita pela sessao nos controllers
                            "/",
                            "/candidate/login", "/candidate/create", "/candidate/signIn",
                            "/candidate/logout",
                            "/company/login", "/company/create", "/company/signIn",
                            "/company/logout"
                    ).permitAll().requestMatchers(PERMIT_ALL_LIST).permitAll();

                    auth.anyRequest().authenticated();
                })
                // paginas do candidato: sem sessao valida, volta para o login em vez de 403
                .exceptionHandling(ex -> ex.authenticationEntryPoint((request, response, e) -> {
                    var path = request.getRequestURI();
                    if (path.startsWith("/candidate/profile") || path.startsWith("/candidate/jobs") || path.startsWith("/candidate/applications") || path.equals("/candidate/password")) {
                        response.sendRedirect("/candidate/login");
                    } else if (path.equals("/company/jobs") || path.startsWith("/company/jobs/")
                            || path.startsWith("/company/applications") || path.equals("/company/profile") || path.equals("/company/password")) {
                        response.sendRedirect("/company/login");
                    } else {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN);
                    }
                }).accessDeniedHandler((request, response, e) -> {
                    // formulario aberto depois que a sessao expirou
                    if (e instanceof org.springframework.security.web.csrf.CsrfException) {
                        response.sendRedirect("/");
                    } else {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN);
                    }
                }))
                .addFilterBefore(securityCandidateFilter, BasicAuthenticationFilter.class)
                .addFilterBefore(securityCompanyFilter, BasicAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}