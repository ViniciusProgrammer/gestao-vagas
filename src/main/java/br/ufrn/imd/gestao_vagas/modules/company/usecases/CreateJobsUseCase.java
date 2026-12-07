package br.ufrn.imd.gestao_vagas.modules.company.usecases;

import br.ufrn.imd.gestao_vagas.exceptions.CompanyNotFoundException;
import br.ufrn.imd.gestao_vagas.modules.company.entities.JobEntity;
import br.ufrn.imd.gestao_vagas.modules.company.repositories.CompanyRepository;
import br.ufrn.imd.gestao_vagas.modules.company.repositories.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CreateJobsUseCase {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private CompanyRepository companyRepository;

    public CreateJobsUseCase(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public JobEntity execute(JobEntity jobEntity) {
        companyRepository.findById(jobEntity.getCompanyId()).orElseThrow(() -> {
           throw new CompanyNotFoundException();
        });

        return jobRepository.save(jobEntity);
    }
}