package br.ufrn.imd.gestao_vagas.modules.candidate.repository;

import br.ufrn.imd.gestao_vagas.modules.candidate.entity.ApplyJobEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ApplyJobRepository extends JpaRepository<ApplyJobEntity, UUID> {
    boolean existsByCandidateIdAndJobId(java.util.UUID candidateId, java.util.UUID jobId);
    java.util.List<ApplyJobEntity> findByCandidateId(java.util.UUID candidateId);
    java.util.List<ApplyJobEntity> findByJobId(java.util.UUID jobId);
    void deleteByJobId(java.util.UUID jobId);

}
