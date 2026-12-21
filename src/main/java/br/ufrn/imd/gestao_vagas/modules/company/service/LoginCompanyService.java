package br.ufrn.imd.gestao_vagas.modules.company.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import br.ufrn.imd.gestao_vagas.modules.candidate.dto.Token;
import br.ufrn.imd.gestao_vagas.modules.company.dto.AuthCompanyDTO;
import br.ufrn.imd.gestao_vagas.modules.company.usecases.AuthCompanyUseCase;

/** Login da empresa: chama o caso de uso direto (sem HTTP). */
@Service
public class LoginCompanyService {

    @Autowired
    private AuthCompanyUseCase authCompanyUseCase;

    public Token execute(String username, String password) {
        try {
            var result = authCompanyUseCase.execute(new AuthCompanyDTO(password, username));
            var token = new Token();
            token.setAccess_token(result.getAcess_token());
            token.setExpires_in(result.getExpires_in());
            token.setRoles(List.of("COMPANY"));
            return token;
        } catch (Exception e) {
            throw new HttpClientErrorException(HttpStatus.UNAUTHORIZED);
        }
    }
}
