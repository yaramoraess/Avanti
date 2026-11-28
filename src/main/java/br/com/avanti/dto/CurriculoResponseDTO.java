package br.com.avanti.dto;

import java.time.LocalDateTime;

public class CurriculoResponseDTO {

    private Integer id;
    private Long candidatoUsuarioId;
    private String caminhoPdf;
    private String resumoProfissional;
    private Boolean ativo;
    private LocalDateTime dataCadastro;

    public CurriculoResponseDTO() {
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

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDateTime dataCadastro) {
        this.dataCadastro = dataCadastro;
    }
}
