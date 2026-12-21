package br.ufrn.imd.gestao_vagas.modules.candidate.service;

import java.sql.Timestamp;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.ufrn.imd.gestao_vagas.modules.candidate.dto.JobDTO;
import br.ufrn.imd.gestao_vagas.modules.candidate.usecases.ListAllByJobsFilterUseCase;

@Service
public class FindJobsService {

    @Autowired
    private CandidateTokenReader tokenReader;

    @Autowired
    private ListAllByJobsFilterUseCase listAllByJobsFilterUseCase;

    public List<JobDTO> execute(String token, String filter) {
        tokenReader.candidateId(token);
        return listAllByJobsFilterUseCase.execute(filter).stream()
                .map(job -> new JobDTO(job.getId(), job.getDescription(), job.getBenefits(), job.getLevel(),
                        job.getCompanyId(), job.getCreateAt() == null ? null : Timestamp.valueOf(job.getCreateAt())))
                .toList();
    }
}
