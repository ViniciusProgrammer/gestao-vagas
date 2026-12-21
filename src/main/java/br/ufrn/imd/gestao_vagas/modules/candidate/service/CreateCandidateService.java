package br.ufrn.imd.gestao_vagas.modules.candidate.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.ufrn.imd.gestao_vagas.modules.candidate.CandidateEntity;
import br.ufrn.imd.gestao_vagas.modules.candidate.dto.CreateCandidateDTO;
import br.ufrn.imd.gestao_vagas.modules.candidate.usecases.CreateCandidateUseCase;
import jakarta.validation.Validator;

@Service
public class CreateCandidateService {

    @Autowired
    private CreateCandidateUseCase createCandidateUseCase;

    @Autowired
    private Validator validator;

    /** Lanca IllegalArgumentException com a mensagem a mostrar na tela. */
    public void execute(CreateCandidateDTO dto) {
        var candidate = new CandidateEntity();
        candidate.setUsername(dto.getUsername());
        candidate.setPassword(dto.getPassword());
        candidate.setName(dto.getName());
        candidate.setEmail(dto.getEmail());
        candidate.setDescription(dto.getDescription());

        var violations = validator.validate(candidate);
        if (!violations.isEmpty()) {
            throw new IllegalArgumentException(violations.iterator().next().getMessage());
        }
        try {
            createCandidateUseCase.execute(candidate);
        } catch (Exception e) {
            throw new IllegalArgumentException("Usuário ou e-mail já cadastrado");
        }
    }
}
