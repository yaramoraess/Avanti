package br.com.avanti.interfaces;

import br.com.avanti.model.Candidatura;

import java.util.List;
import java.util.Optional;

public interface ICandidaturaService {

    Candidatura salvar(Candidatura candidatura);

    List<Candidatura> listarTodos();

    Optional<Candidatura> buscarPorId(Integer id);

    List<Candidatura> listarPorCandidato(Long usuarioId);

    List<Candidatura> listarPorVaga(Long usuarioId);

    Candidatura atualizarStatus(Integer id, String novoStatus);

    void excluirPorId(Integer id);
}
