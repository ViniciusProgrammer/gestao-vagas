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

        http.csrf(csrf -> csrf.disable())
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
                    if (path.equals("/candidate/profile") || path.startsWith("/candidate/jobs") || path.equals("/candidate/applications")) {
                        response.sendRedirect("/candidate/login");
                    } else if (path.equals("/company/jobs") || path.startsWith("/company/jobs/")) {
                        response.sendRedirect("/company/login");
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