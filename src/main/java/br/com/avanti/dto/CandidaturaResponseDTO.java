package br.com.avanti.dto;

import java.time.LocalDateTime;

public class CandidaturaResponseDTO {

    private Integer id;
    private Long candidatoUsuarioId;
    private Long vagaId;
    private LocalDateTime dataCandidatura;
    private String status;

    public CandidaturaResponseDTO() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public LocalDateTime getDataCandidatura() {
        return dataCandidatura;
    }

    public void setDataCandidatura(LocalDateTime dataCandidatura) {
        this.dataCandidatura = dataCandidatura;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
