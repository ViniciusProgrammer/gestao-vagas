package br.ufrn.imd.gestao_vagas.modules.company.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
    @Size(max = 255, message = "O campo [description] aceita no máximo 255 caracteres")
    private String description;

    @NotBlank(message = "Este campo é obrigatório")
    @Schema(
            example = "GYMPass, Plano de saúde",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @Size(max = 1000, message = "O campo [benefits] aceita no máximo 1000 caracteres")
    private String benefits;

    @NotBlank(message = "Este campo é obrigatório")
    @Schema(
            example = "JUNIOR",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @Size(max = 255, message = "O campo [level] aceita no máximo 255 caracteres")
    private String level;
}