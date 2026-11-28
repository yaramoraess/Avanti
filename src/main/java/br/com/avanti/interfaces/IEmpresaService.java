package br.com.avanti.interfaces;

import br.com.avanti.model.Empresa;

import java.util.List;
import java.util.Optional;

public interface IEmpresaService {

    Empresa salvar(Empresa empresa);

    List<Empresa> listarTodos();

    Optional<Empresa> buscarPorId(Long id);

    Optional<Empresa> buscarPorEmailUsuario(String email);

    Optional<Empresa> buscarPorCnpj(String cnpj);

    void excluirPorId(Long id);
}
