package br.ufrn.imd.gestao_vagas.modules.company.service;

import java.sql.Timestamp;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.ufrn.imd.gestao_vagas.modules.candidate.dto.JobDTO;
import br.ufrn.imd.gestao_vagas.modules.company.repositories.JobRepository;

@Service
public class ListAllJobsCompanyService {

    @Autowired
    private CompanyTokenReader tokenReader;

    @Autowired
    private JobRepository jobRepository;

    public List<JobDTO> execute(String token) {
        return jobRepository.findByCompanyId(tokenReader.companyId(token)).stream()
                .map(job -> new JobDTO(job.getId(), job.getDescription(), job.getBenefits(), job.getLevel(),
                        job.getCompanyId(), job.getCreateAt() == null ? null : Timestamp.valueOf(job.getCreateAt())))
                .toList();
    }
}
