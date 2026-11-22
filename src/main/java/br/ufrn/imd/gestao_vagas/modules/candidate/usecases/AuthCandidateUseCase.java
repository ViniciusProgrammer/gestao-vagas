
package br.ufrn.imd.gestao_vagas.modules.candidate.usecases;

import br.ufrn.imd.gestao_vagas.modules.candidate.CandidateRepository;
import br.ufrn.imd.gestao_vagas.modules.candidate.dto.AuthCandicateRequestDTO;
import br.ufrn.imd.gestao_vagas.modules.candidate.dto.AuthCandidateResponseDTO;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.naming.AuthenticationException;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;

@Service
public class AuthCandidateUseCase {

    @Value("${security.token.secret.candidate}")
    private String secretKey;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public AuthCandidateResponseDTO excute(
            AuthCandicateRequestDTO authCandicateRequestDTO
    ) throws AuthenticationException {

        var candidate = candidateRepository
                .findByUsername(authCandicateRequestDTO.username())
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Username/password incorrect"
                        )
                );

        var passwordMatches = passwordEncoder.matches(
                authCandicateRequestDTO.password(),
                candidate.getPassword()
        );

        if (!passwordMatches) {
            throw new AuthenticationException();
        }

        Algorithm algorithm = Algorithm.HMAC256(secretKey);

        var expiresIn = Instant.now().plus(Duration.ofMinutes(10));

        var token = JWT.create()
                .withIssuer("javagas")
                .withSubject(candidate.getId().toString())
                .withClaim("roles", Arrays.asList("CANDIDATE"))
                .withExpiresAt(expiresIn)
                .sign(algorithm);

        return AuthCandidateResponseDTO.builder()
                .acess_token(token)
                .expires_in(expiresIn.toEpochMilli())
                .build();
    }
}
