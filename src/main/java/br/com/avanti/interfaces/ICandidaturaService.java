package br.com.avanti.interfaces;

import br.com.avanti.model.Candidatura;

import java.util.List;
import java.util.Optional;

public interface ICandidaturaService {

    Candidatura salvar(Candidatura candidatura);

    List<Candidatura> listarTodas();

    Optional<Candidatura> buscarPorId(Integer id);

    List<Candidatura> listarPorCandidato(Long usuarioId);

    List<Candidatura> listarPorVaga(Long usuarioId);

    void excluirPorId(Integer id);
}
