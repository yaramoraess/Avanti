package br.com.avanti.interfaces;

import br.com.avanti.model.Curriculo;

import java.util.List;
import java.util.Optional;

public interface ICurriculoService {

    Curriculo salvar(Curriculo curriculo);

    List<Curriculo> listarTodos();

    Optional<Curriculo> buscarPorId(Integer id);

    List<Curriculo> listarPorCandidato(Long usuarioId);

    List<Curriculo> listarAtivosPorCandidato(Long usuarioId);

    void excluirPorId(Integer id);
}
