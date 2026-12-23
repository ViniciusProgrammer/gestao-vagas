package br.ufrn.imd.gestao_vagas.modules.company.repositories;

import br.ufrn.imd.gestao_vagas.modules.company.entities.JobEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JobRepository extends JpaRepository<JobEntity, UUID> {

    List<JobEntity> findByDescriptionContainingIgnoreCase(String description);

    List<JobEntity> findByDescriptionContainingIgnoreCaseOrLevelContainingIgnoreCaseOrBenefitsContainingIgnoreCase(
            String description, String level, String benefits);
    org.springframework.data.domain.Page<JobEntity> findByDescriptionContainingIgnoreCaseOrLevelContainingIgnoreCaseOrBenefitsContainingIgnoreCase(
            String description, String level, String benefits, org.springframework.data.domain.Pageable pageable);

    List<JobEntity> findByCompanyId(UUID companyId);

}