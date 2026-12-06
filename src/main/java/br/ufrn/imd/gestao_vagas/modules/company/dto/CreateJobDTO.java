package br.ufrn.imd.gestao_vagas.modules.company.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateJobDTO {

    @NotBlank(message = "Este campo é obrigatório")
    @Schema(
            example = "Vaga para pessoa desenvolvedora junior",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String description;

    @NotBlank(message = "Este campo é obrigatório")
    @Schema(
            example = "GYMPass, Plano de saúde",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String benefits;

    @NotBlank(message = "Este campo é obrigatório")
    @Schema(
            example = "JUNIOR",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String level;
}