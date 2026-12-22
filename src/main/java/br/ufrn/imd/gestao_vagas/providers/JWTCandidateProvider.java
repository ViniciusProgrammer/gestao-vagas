
package br.ufrn.imd.gestao_vagas.providers;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@lombok.extern.slf4j.Slf4j
@Service
public class JWTCandidateProvider {

    @Value("${security.token.secret.candidate}")
    private String secretKey;

    public DecodedJWT validateToken(String token) {

        if (token == null || !token.startsWith("Bearer ")) {
            return null;
        }

        token = token.substring(7);

        Algorithm algorithm = Algorithm.HMAC256(secretKey);

        try {
            return JWT.require(algorithm)
                    .withIssuer("javagas")
                    .build()
                    .verify(token);

        } catch (JWTVerificationException e) {
            log.warn("JWT inválido: {}", e.getMessage());
            return null;
        }
    }
}
