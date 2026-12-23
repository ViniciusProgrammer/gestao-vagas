package br.ufrn.imd.gestao_vagas.modules.candidate.entity;

public enum StatusVaga {
    EM_ANALISE("EM ANÁLISE"),
    APROVADA("APROVADA"),
    RECUSADA("RECUSADA");

    private final String status;

    StatusVaga(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
