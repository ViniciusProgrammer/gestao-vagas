package br.ufrn.imd.gestao_vagas.modules.candidate.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CandidateRequestDTO(
        @NotBlank(message = "O campo [username] é obrigatório")
        @Pattern(regexp = "\\S+", message = "O campo [username] não deve conter espaços")
        @Size(max = 255)
        String username,
        @NotBlank(message = "O campo [email] é obrigatório")
        @Email(message = "O campo [email] deve conter um email válido")
        @Size(max = 255)
        String email,
        @NotBlank(message = "O campo [password] é obrigatório")
        @Size(min = 10, max = 72, message = "O campo [password] deve conter entre (10) e (72) caracteres")
        String password,
        @Size(max = 255)
        String name,
        @Size(max = 1000)
        String description,
        @Size(max = 255)
        String curriculum) {
}
