
package br.ufrn.imd.gestao_vagas.modules.candidate.useCases;

import br.ufrn.imd.gestao_vagas.exceptions.JobNotFoundException;
import br.ufrn.imd.gestao_vagas.exceptions.UserNotFoundException;
import br.ufrn.imd.gestao_vagas.modules.candidate.CandidateEntity;
import br.ufrn.imd.gestao_vagas.modules.candidate.CandidateRepository;
import br.ufrn.imd.gestao_vagas.modules.candidate.entity.ApplyJobEntity;
import br.ufrn.imd.gestao_vagas.modules.candidate.repository.ApplyJobRepository;
import br.ufrn.imd.gestao_vagas.modules.candidate.usecases.ApplyJobCandidateUseCase;
import br.ufrn.imd.gestao_vagas.modules.company.entities.JobEntity;
import br.ufrn.imd.gestao_vagas.modules.company.repositories.JobRepository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ApplyJobCandidateUseCaseTest {

    @InjectMocks
    private ApplyJobCandidateUseCase applyJobCandidateUseCase;

    @Mock
    private CandidateRepository candidateRepository;

    @Mock
    private JobRepository jobRepository;

    @Mock
    private ApplyJobRepository applyJobRepository;

    @Test
    @DisplayName("Should not be able to apply for a job with candidate not found")
    public void shouldNotBeAbleToApplyJobWithCandidateNotFound() {

        var idCandidate = UUID.randomUUID();
        var idJob = UUID.randomUUID();

        when(candidateRepository.findById(idCandidate))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                applyJobCandidateUseCase.execute(idCandidate, idJob)
        ).isInstanceOf(UserNotFoundException.class);
    }

    @Test
    @DisplayName("Should not be able to apply for a job with job not found")
    public void shouldNotBeAbleToApplyJobWithJobNotFound() {

        var idCandidate = UUID.randomUUID();
        var idJob = UUID.randomUUID();

        var candidate = new CandidateEntity();

        when(candidateRepository.findById(idCandidate))
                .thenReturn(Optional.of(candidate));

        when(jobRepository.findById(idJob))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                applyJobCandidateUseCase.execute(idCandidate, idJob)
        ).isInstanceOf(JobNotFoundException.class);
    }

    @Test
    @DisplayName("Should be able to create a new Apply Job")
    public void shouldBeAbleToCreateANewApplyJob() {

        var idCandidate = UUID.randomUUID();
        var idJob = UUID.randomUUID();

        var savedApplyJob = ApplyJobEntity.builder()
                .id(UUID.randomUUID())
                .candidateId(idCandidate)
                .jobId(idJob)
                .build();

        when(candidateRepository.findById(idCandidate))
                .thenReturn(Optional.of(new CandidateEntity()));

        when(jobRepository.findById(idJob))
                .thenReturn(Optional.of(new JobEntity()));

        when(applyJobRepository.save(any(ApplyJobEntity.class)))
                .thenReturn(savedApplyJob);

        var result = applyJobCandidateUseCase.execute(idCandidate, idJob);

        assertThat(result).isNotNull();
        assertThat(result).hasFieldOrProperty("id");
        assertThat(result.getId()).isNotNull();
    }
}
