package br.com.avanti.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CurriculoRequestDTO {

    @NotNull
    private Long candidatoUsuarioId;

    @NotBlank
    @Size(max = 500)
    private String caminhoPdf;

    @Size(max = 1000)
    private String resumoProfissional;

    private Boolean ativo;

    public CurriculoRequestDTO() {
    }

    public Long getCandidatoUsuarioId() {
        return candidatoUsuarioId;
    }

    public void setCandidatoUsuarioId(Long candidatoUsuarioId) {
        this.candidatoUsuarioId = candidatoUsuarioId;
    }

    public String getCaminhoPdf() {
        return caminhoPdf;
    }

    public void setCaminhoPdf(String caminhoPdf) {
        this.caminhoPdf = caminhoPdf;
    }

    public String getResumoProfissional() {
        return resumoProfissional;
    }

    public void setResumoProfissional(String resumoProfissional) {
        this.resumoProfissional = resumoProfissional;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }
}
