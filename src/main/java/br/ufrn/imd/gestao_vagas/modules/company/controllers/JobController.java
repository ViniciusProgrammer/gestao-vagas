package br.ufrn.imd.gestao_vagas.modules.company.controllers;

import br.ufrn.imd.gestao_vagas.modules.company.dto.CreateJobDTO;
import br.ufrn.imd.gestao_vagas.modules.company.entities.JobEntity;
import br.ufrn.imd.gestao_vagas.modules.company.repositories.JobRepository;
import br.ufrn.imd.gestao_vagas.modules.company.usecases.CreateJobsUseCase;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import java.util.UUID;

@RestController
@RequestMapping("/company/job")
@org.springframework.security.access.prepost.PreAuthorize("hasRole('COMPANY')")
public class JobController {

    private final CreateJobsUseCase createJobsUseCase;
    private final JobRepository jobRepository;

    public JobController(CreateJobsUseCase createJobsUseCase, JobRepository jobRepository) {
        this.createJobsUseCase = createJobsUseCase;
        this.jobRepository = jobRepository;
    }

    @GetMapping("/")
    public ResponseEntity<Object> list(Authentication authentication) {
        var companyId = UUID.fromString(authentication.getName());
        return ResponseEntity.ok().body(this.jobRepository.findByCompanyId(companyId));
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