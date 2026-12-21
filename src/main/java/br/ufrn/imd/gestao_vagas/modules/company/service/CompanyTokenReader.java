package br.ufrn.imd.gestao_vagas.modules.company.service;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

import br.ufrn.imd.gestao_vagas.providers.JWTprovider;

/** Valida o token JWT guardado na sessao e devolve o id da empresa. */
@Component
public class CompanyTokenReader {

    @Autowired
    private JWTprovider jwtProvider;

    public UUID companyId(String token) {
        var decoded = token == null ? null : jwtProvider.validateToken("Bearer " + token);
        if (decoded == null) {
            throw new HttpClientErrorException(HttpStatus.UNAUTHORIZED);
        }
        return UUID.fromString(decoded.getSubject());
    }
}
