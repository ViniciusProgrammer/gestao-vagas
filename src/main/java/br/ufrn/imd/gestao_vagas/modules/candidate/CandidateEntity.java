package br.ufrn.imd.gestao_vagas.modules.candidate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity(name = "candidate")
public class CandidateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Schema(example = "Vinicius Souza", requiredMode = Schema.RequiredMode.REQUIRED, description = "Nome do candidato")
    private String name;

    @NotBlank
    @Pattern(regexp = "\\S+", message = "O campo [username] não deve conter espaço")
    @Schema(example = "viniciussouza", requiredMode = Schema.RequiredMode.REQUIRED, description = "Username do candidato")
    @jakarta.persistence.Column(unique = true)
    private String username;

    @NotBlank(message = "O campo [email] é obrigatório")
    @Email(message = "O campo (Email) deve conter um email válido")
    @Schema(example = "vinicius@gmail.com", requiredMode = Schema.RequiredMode.REQUIRED, description = "Email do candidato")
    @jakarta.persistence.Column(unique = true)
    private String email;

    @NotBlank(message = "O campo [password] é obrigatório")
    @Length(min = 10, max = 72, message = "A senha deve ter entre (10) e (72) caracteres")
    @Schema(example = "admin1234", minLength = 10, maxLength = 72, requiredMode = Schema.RequiredMode.REQUIRED, description = "Senha do candidato")
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.WRITE_ONLY)
    private String password;

    @Schema(example = "Desenvolvedor java", requiredMode = Schema.RequiredMode.REQUIRED, description = "Breve descrição do candidato")
    @jakarta.persistence.Column(length = 1000)
    private String description;
    private String curriculum;

    @CreationTimestamp
    private LocalDateTime createAt;
}
