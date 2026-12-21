package br.ufrn.imd.gestao_vagas.modules.candidate.service;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.ufrn.imd.gestao_vagas.modules.candidate.usecases.ApplyJobCandidateUseCase;

@Service
public class ApplyJobService {

    @Autowired
    private CandidateTokenReader tokenReader;

    @Autowired
    private ApplyJobCandidateUseCase applyJobCandidateUseCase;

    public String execute(String token, UUID idJob) {
        var applied = applyJobCandidateUseCase.execute(tokenReader.candidateId(token), idJob);
        return applied.getId().toString();
    }
}
