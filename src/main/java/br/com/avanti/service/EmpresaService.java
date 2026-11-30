package br.com.avanti.service;

import br.com.avanti.interfaces.IEmpresaService;
import br.com.avanti.model.Empresa;
import br.com.avanti.model.Usuario;
import br.com.avanti.repository.EmpresaRepository;
import br.com.avanti.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class EmpresaService extends AbstractCrudService<Empresa, Long> implements IEmpresaService {

    private final EmpresaRepository empresaRepository;
    private final UsuarioRepository usuarioRepository;

    public EmpresaService(EmpresaRepository empresaRepository, UsuarioRepository usuarioRepository) {
        super(empresaRepository);
        this.empresaRepository = empresaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public Empresa salvar(Empresa empresa) {
        if (empresa.getUsuario() == null || empresa.getUsuario().getId() == null) {
            throw new IllegalArgumentException("A empresa deve estar associada a um usuário existente.");
        }

        Long usuarioId = empresa.getUsuario().getId();
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Não existe usuário com o ID associado à empresa."
                ));

        empresaRepository.findByCnpj(empresa.getCnpj())
                .filter(existente -> !existente.getUsuarioId().equals(usuarioId))
                .ifPresent(existente -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Este CNPJ já pertence a outra empresa.");
                });

        empresa.setUsuario(usuario);
        return empresaRepository.save(empresa);
    }

    public Optional<Empresa> buscarPorEmailUsuario(String email) {
        return empresaRepository.findByUsuarioEmail(email);
    }

    public Optional<Empresa> buscarPorCnpj(String cnpj) {
        return empresaRepository.findByCnpj(cnpj);
    }

}
