package br.ufrn.imd.gestao_vagas.modules.candidate.usecases;

import br.ufrn.imd.gestao_vagas.modules.company.entities.JobEntity;
import br.ufrn.imd.gestao_vagas.modules.company.repositories.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListAllByJobsFilterUseCase {

    @Autowired
    private JobRepository jobRepository;

    public List<JobEntity> execute(String filter) {
        return this.jobRepository.findByDescriptionContainingIgnoreCaseOrLevelContainingIgnoreCaseOrBenefitsContainingIgnoreCase(filter, filter, filter);
    }
}
