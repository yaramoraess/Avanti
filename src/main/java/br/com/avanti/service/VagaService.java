package br.com.avanti.service;

import br.com.avanti.interfaces.IVagaService;
import br.com.avanti.model.Empresa;
import br.com.avanti.model.Vaga;
import br.com.avanti.repository.EmpresaRepository;
import br.com.avanti.repository.CandidaturaRepository;
import br.com.avanti.repository.VagaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class VagaService extends AbstractCrudService<Vaga, Long> implements IVagaService {

    private final VagaRepository vagaRepository;
    private final EmpresaRepository empresaRepository;
    private final CandidaturaRepository candidaturaRepository;

    public VagaService(
            VagaRepository vagaRepository,
            EmpresaRepository empresaRepository,
            CandidaturaRepository candidaturaRepository
    ) {
        super(vagaRepository);
        this.vagaRepository = vagaRepository;
        this.empresaRepository = empresaRepository;
        this.candidaturaRepository = candidaturaRepository;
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

    public List<Vaga> listarPorStatus(String status) {
        return vagaRepository.findByStatus(status);
    }

    public List<Vaga> listarPorEmpresa(Long usuarioId) {
        return vagaRepository.findByEmpresaUsuarioId(usuarioId);
    }

    @Transactional
    public Vaga atualizarStatus(Long id, String novoStatus) {
        if (!"ATIVA".equals(novoStatus) && !"INATIVA".equals(novoStatus)) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Status desconhecido. Use ATIVA ou INATIVA."
            );
        }

        Vaga vaga = vagaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vaga não encontrada."));
        vaga.setStatus(novoStatus);
        Vaga vagaAtualizada = vagaRepository.save(vaga);

        if ("INATIVA".equals(novoStatus)) {
            var candidaturasAbertas = candidaturaRepository.findByVagaId(id).stream()
                    .filter(candidatura -> "ENVIADA".equals(candidatura.getStatus())
                            || "EM_ANALISE".equals(candidatura.getStatus()))
                    .toList();
            candidaturasAbertas.forEach(candidatura -> candidatura.setStatus("REPROVADA"));
            candidaturaRepository.saveAll(candidaturasAbertas);
        }

        return vagaAtualizada;
    }

}
