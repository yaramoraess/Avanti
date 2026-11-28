package br.com.avanti.dto;

import jakarta.validation.constraints.NotNull;

public class CandidaturaRequestDTO {

    @NotNull
    private Long candidatoUsuarioId;

    @NotNull
    private Long vagaId;

    public CandidaturaRequestDTO() {
    }

    public Long getCandidatoUsuarioId() {
        return candidatoUsuarioId;
    }

    public void setCandidatoUsuarioId(Long candidatoUsuarioId) {
        this.candidatoUsuarioId = candidatoUsuarioId;
    }

    public Long getVagaId() {
        return vagaId;
    }

    public void setVagaId(Long vagaId) {
        this.vagaId = vagaId;
    }
}
