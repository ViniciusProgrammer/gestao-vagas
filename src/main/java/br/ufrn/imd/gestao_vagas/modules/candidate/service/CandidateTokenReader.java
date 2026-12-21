package br.ufrn.imd.gestao_vagas.modules.candidate.service;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

import br.ufrn.imd.gestao_vagas.providers.JWTCandidateProvider;

/** Valida o token JWT guardado na sessao e devolve o id do candidato. */
@Component
public class CandidateTokenReader {

    @Autowired
    private JWTCandidateProvider jwtCandidateProvider;

    public UUID candidateId(String token) {
        var decoded = token == null ? null : jwtCandidateProvider.validateToken("Bearer " + token);
        if (decoded == null) {
            throw new HttpClientErrorException(HttpStatus.UNAUTHORIZED);
        }
        return UUID.fromString(decoded.getSubject());
    }
}
