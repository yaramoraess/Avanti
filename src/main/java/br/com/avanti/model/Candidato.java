package br.com.avanti.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Column;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "Candidato")
public class Candidato extends UsuarioVinculado {

    @Column(name = "data_nascimento")
    private LocalDate dataNascimento;

    @Column(name = "objetivo_profissional", length = 500)
    private String objetivoProfissional;

    public Candidato() {
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getObjetivoProfissional() {
        return objetivoProfissional;
    }

    public void setObjetivoProfissional(String objetivoProfissional) {
        this.objetivoProfissional = objetivoProfissional;
    }
}
