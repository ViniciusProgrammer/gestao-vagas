package br.ufrn.imd.gestao_vagas.modules.company.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.ufrn.imd.gestao_vagas.modules.company.dto.CreateJobsDTO;
import br.ufrn.imd.gestao_vagas.modules.company.entities.JobEntity;
import br.ufrn.imd.gestao_vagas.modules.company.usecases.CreateJobsUseCase;
import jakarta.validation.Validator;

@Service
public class CreateJobService {

    @Autowired
    private CompanyTokenReader tokenReader;

    @Autowired
    private CreateJobsUseCase createJobsUseCase;

    @Autowired
    private Validator validator;

    /** Lanca IllegalArgumentException com a mensagem a mostrar na tela. */
    public String execute(CreateJobsDTO jobs, String token) {
        var companyId = tokenReader.companyId(token);

        var job = JobEntity.builder()
                .description(jobs.getDescription())
                .benefits(jobs.getBenefits())
                .level(jobs.getLevel())
                .companyId(companyId)
                .build();

        var violations = validator.validate(job);
        if (!violations.isEmpty()) {
            throw new IllegalArgumentException(violations.iterator().next().getMessage());
        }
        return createJobsUseCase.execute(job).getId().toString();
    }
}
