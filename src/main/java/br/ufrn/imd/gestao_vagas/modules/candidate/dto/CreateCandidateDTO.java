package br.ufrn.imd.gestao_vagas.modules.candidate.dto;

import lombok.Data;

@Data
public class CreateCandidateDTO {

    private String username;
    private String password;
    private String name;
    private String email;
    private String description;
}