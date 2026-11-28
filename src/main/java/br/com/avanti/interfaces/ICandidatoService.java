package br.com.avanti.interfaces;

import br.com.avanti.model.Candidato;

import java.util.List;
import java.util.Optional;

public interface ICandidatoService {

    Candidato salvar(Candidato candidato);

    List<Candidato> listarTodos();

    Optional<Candidato> buscarPorId(Long id);

    Optional<Candidato> buscarPorEmailUsuario(String email);

    void excluirPorId(Long id);
}
