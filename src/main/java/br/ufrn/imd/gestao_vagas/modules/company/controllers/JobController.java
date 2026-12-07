package br.ufrn.imd.gestao_vagas.modules.company.controllers;

import br.ufrn.imd.gestao_vagas.modules.company.dto.CreateJobDTO;
import br.ufrn.imd.gestao_vagas.modules.company.entities.JobEntity;
import br.ufrn.imd.gestao_vagas.modules.company.usecases.CreateJobsUseCase;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import java.util.UUID;

@RestController
@RequestMapping("/company/job")
public class JobController {

    private final CreateJobsUseCase createJobsUseCase;

    public JobController(CreateJobsUseCase createJobsUseCase) {
        this.createJobsUseCase = createJobsUseCase;
    }

    @PostMapping("/")
    public ResponseEntity<Object> create(
            @Valid @RequestBody CreateJobDTO createJobDTO,
            Authentication authentication
    ) {

        var companyId = UUID.fromString(authentication.getName());

        try {
            var jobEntity = JobEntity.builder()
                    .description(createJobDTO.getDescription())
                    .benefits(createJobDTO.getBenefits())
                    .level(createJobDTO.getLevel())
                    .companyId(companyId)
                    .build();

            var result = this.createJobsUseCase.execute(jobEntity);

            return ResponseEntity.ok().body(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}