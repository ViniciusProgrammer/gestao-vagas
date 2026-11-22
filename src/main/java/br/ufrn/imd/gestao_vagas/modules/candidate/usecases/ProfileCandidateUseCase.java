
package br.ufrn.imd.gestao_vagas.modules.candidate.usecases;

import br.ufrn.imd.gestao_vagas.modules.candidate.CandidateRepository;
import br.ufrn.imd.gestao_vagas.modules.candidate.dto.ProfileCandidateResponseDTO;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ProfileCandidateUseCase {

    private final CandidateRepository candidateRepository;

    public ProfileCandidateUseCase(
            CandidateRepository candidateRepository
    ) {
        this.candidateRepository = candidateRepository;
    }

    public ProfileCandidateResponseDTO execute(UUID idCandidate) {

        var candidate = this.candidateRepository
                .findById(idCandidate)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found")
                );

        var candidateDTO = ProfileCandidateResponseDTO.builder()
                .description(candidate.getDescription())
                .username(candidate.getUsername())
                .email(candidate.getEmail())
                .name(candidate.getName())
                .id(candidate.getId())
                .build();

        return candidateDTO;
    }
}
