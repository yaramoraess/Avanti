package br.com.avanti.interfaces;

import br.com.avanti.model.Vaga;

import java.util.List;
import java.util.Optional;

public interface IVagaService {

    Vaga salvar(Vaga vaga);

    List<Vaga> listarTodos();

    Optional<Vaga> buscarPorId(Long id);

    List<Vaga> listarPorStatus(String status);

    List<Vaga> listarPorEmpresa(Long usuarioId);

    Vaga atualizarStatus(Long id, String novoStatus);

    void excluirPorId(Long id);
}
