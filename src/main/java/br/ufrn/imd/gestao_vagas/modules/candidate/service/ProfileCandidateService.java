package br.ufrn.imd.gestao_vagas.modules.candidate.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.ufrn.imd.gestao_vagas.modules.candidate.dto.ProfileUserDTO;
import br.ufrn.imd.gestao_vagas.modules.candidate.usecases.ProfileCandidateUseCase;

@Service
public class ProfileCandidateService {

    @Autowired
    private CandidateTokenReader tokenReader;

    @Autowired
    private ProfileCandidateUseCase profileCandidateUseCase;

    public ProfileUserDTO execute(String token) {
        var profile = profileCandidateUseCase.execute(tokenReader.candidateId(token));
        return new ProfileUserDTO(profile.getEmail(), profile.getId(), profile.getDescription(),
                profile.getUsername(), profile.getName());
    }
}
