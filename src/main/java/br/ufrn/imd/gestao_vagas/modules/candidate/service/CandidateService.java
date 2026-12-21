package br.ufrn.imd.gestao_vagas.modules.candidate.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import br.ufrn.imd.gestao_vagas.modules.candidate.dto.AuthCandicateRequestDTO;
import br.ufrn.imd.gestao_vagas.modules.candidate.dto.Token;
import br.ufrn.imd.gestao_vagas.modules.candidate.usecases.AuthCandidateUseCase;

/** Login do candidato: chama o caso de uso direto (sem HTTP). */
@Service
public class CandidateService {

    @Autowired
    private AuthCandidateUseCase authCandidateUseCase;

    public Token login(String username, String password) {
        try {
            var result = authCandidateUseCase.excute(new AuthCandicateRequestDTO(username, password));
            var token = new Token();
            token.setAccess_token(result.getAcess_token());
            token.setExpires_in(result.getExpires_in());
            token.setRoles(List.of("CANDIDATE"));
            return token;
        } catch (Exception e) {
            throw new HttpClientErrorException(HttpStatus.UNAUTHORIZED);
        }
    }
}
