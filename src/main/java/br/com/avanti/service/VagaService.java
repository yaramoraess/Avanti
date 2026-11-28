package br.com.avanti.service;

import br.com.avanti.interfaces.IVagaService;
import br.com.avanti.model.Empresa;
import br.com.avanti.model.Vaga;
import br.com.avanti.repository.EmpresaRepository;
import br.com.avanti.repository.VagaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class VagaService implements IVagaService {

    private final VagaRepository vagaRepository;
    private final EmpresaRepository empresaRepository;

    public VagaService(VagaRepository vagaRepository, EmpresaRepository empresaRepository) {
        this.vagaRepository = vagaRepository;
        this.empresaRepository = empresaRepository;
    }

    public Vaga salvar(Vaga vaga) {
        BigDecimal salario = vaga.getSalario();
        if (salario != null && salario.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("O salário não pode ser negativo.");
        }

        String status = vaga.getStatus();
        if (!"ATIVA".equals(status) && !"INATIVA".equals(status)) {
            throw new IllegalArgumentException("O status da vaga deve ser ATIVA ou INATIVA.");
        }

        Empresa empresaAssociada = vaga.getEmpresa();
        if (empresaAssociada == null) {
            throw new IllegalArgumentException("A vaga deve estar associada a uma empresa existente.");
        }

        if (empresaAssociada.getUsuario() == null
                || empresaAssociada.getUsuario().getId() == null) {
            throw new IllegalArgumentException(
                    "A empresa associada deve possuir um usuário com ID."
            );
        }

        Long empresaId = empresaAssociada.getUsuario().getId();
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Não existe empresa com o ID associado à vaga."
                ));
        vaga.setEmpresa(empresa);
        return vagaRepository.save(vaga);
    }

    public List<Vaga> listarTodos() {
        return vagaRepository.findAll();
    }

    public Optional<Vaga> buscarPorId(Long id) {
        return vagaRepository.findById(id);
    }

    public List<Vaga> listarPorStatus(String status) {
        return vagaRepository.findByStatus(status);
    }

    public List<Vaga> listarPorEmpresa(Long usuarioId) {
        return vagaRepository.findByEmpresaUsuarioId(usuarioId);
    }

    public void excluirPorId(Long id) {
        vagaRepository.deleteById(id);
    }
}
