package br.com.avanti.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class VagaRequestDTO {

    @NotBlank
    @Size(max = 220)
    private String titulo;

    @NotBlank
    @Size(max = 2000)
    private String descricao;

    @NotBlank
    @Size(max = 50)
    private String areaAtuacao;

    @NotBlank
    @Size(max = 150)
    private String localizacao;

    @NotBlank
    @Size(max = 50)
    private String tipoContrato;

    @DecimalMin("0.0")
    private BigDecimal salario;

    @Pattern(regexp = "ATIVA|INATIVA")
    private String status;

    @NotNull
    private Long empresaUsuarioId;

    public VagaRequestDTO() {
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getAreaAtuacao() {
        return areaAtuacao;
    }

    public void setAreaAtuacao(String areaAtuacao) {
        this.areaAtuacao = areaAtuacao;
    }

    public String getLocalizacao() {
        return localizacao;
    }

    public void setLocalizacao(String localizacao) {
        this.localizacao = localizacao;
    }

    public String getTipoContrato() {
        return tipoContrato;
    }

    public void setTipoContrato(String tipoContrato) {
        this.tipoContrato = tipoContrato;
    }

    public BigDecimal getSalario() {
        return salario;
    }

    public void setSalario(BigDecimal salario) {
        this.salario = salario;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getEmpresaUsuarioId() {
        return empresaUsuarioId;
    }

    public void setEmpresaUsuarioId(Long empresaUsuarioId) {
        this.empresaUsuarioId = empresaUsuarioId;
    }
}
