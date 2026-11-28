package br.com.avanti.interfaces;

import br.com.avanti.model.Usuario;

import java.util.List;
import java.util.Optional;

public interface IUsuarioService {

    Usuario salvar(Usuario usuario);

    List<Usuario> listarTodos();

    Optional<Usuario> buscarPorId(Long id);

    Optional<Usuario> buscarPorEmail(String email);

    void excluirPorId(Long id);
}
