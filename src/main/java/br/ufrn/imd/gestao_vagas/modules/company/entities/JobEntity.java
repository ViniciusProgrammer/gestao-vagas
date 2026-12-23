package br.ufrn.imd.gestao_vagas.modules.company.entities;

import io.swagger.v3.oas.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "job")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JobEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank(message = "Este campo é obrigatório")
    @Schema(example = "Vaga para Design")
    @Size(max = 255, message = "O campo [description] aceita no máximo 255 caracteres")
    private String description;

    @NotBlank(message = "Este campo é obrigatório")
    @Schema(example = "GYMPass, plano de saúde")
    @Column(length = 1000)
    @Size(max = 1000, message = "O campo [benefits] aceita no máximo 1000 caracteres")
    private String benefits;

    @NotBlank(message = "Este campo é obrigatório")
    @Schema(example = "SENIOR")
    @Size(max = 255, message = "O campo [level] aceita no máximo 255 caracteres")
    private String level;

    @Column(name = "company_id", nullable = false)
    private UUID companyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "company_id",
            insertable = false,
            updatable = false
    )
    @JsonIgnore
    private CompanyEntity companyEntity;

    @CreationTimestamp
    private LocalDateTime createAt;
}