package br.ufrn.imd.gestao_vagas.modules.company.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.ufrn.imd.gestao_vagas.modules.company.dto.CreateCompanyDTO;
import br.ufrn.imd.gestao_vagas.modules.company.entities.CompanyEntity;
import br.ufrn.imd.gestao_vagas.modules.company.usecases.CreateCompanyUseCase;
import jakarta.validation.Validator;

@Service
public class CreateCompanyService {

    @Autowired
    private CreateCompanyUseCase createCompanyUseCase;

    @Autowired
    private Validator validator;

    /** Lanca IllegalArgumentException com a mensagem a mostrar na tela. */
    public String execute(CreateCompanyDTO dto) {
        var company = CompanyEntity.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .website(dto.getWebsite())
                .description(dto.getDescription())
                .name(dto.getName())
                .password(dto.getPassword())
                .build();

        var violations = validator.validate(company);
        if (!violations.isEmpty()) {
            throw new IllegalArgumentException(violations.iterator().next().getMessage());
        }
        try {
            return createCompanyUseCase.execute(company).getId().toString();
        } catch (Exception e) {
            throw new IllegalArgumentException("Usuário ou e-mail já cadastrado");
        }
    }
}
