package br.ufrn.imd.gestao_vagas.modules.candidate.usecases;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import br.ufrn.imd.gestao_vagas.modules.company.entities.JobEntity;
import br.ufrn.imd.gestao_vagas.modules.company.repositories.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class ListAllByJobsFilterUseCase {

    @Autowired
    private JobRepository jobRepository;

    public Page<JobEntity> execute(String filter, int page, int size) {
        var pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "createAt"));
        return this.jobRepository.findByDescriptionContainingIgnoreCaseOrLevelContainingIgnoreCaseOrBenefitsContainingIgnoreCase(
                filter, filter, filter, pageable);
    }
}
