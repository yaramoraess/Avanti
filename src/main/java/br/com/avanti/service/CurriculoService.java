package br.com.avanti.service;

import br.com.avanti.interfaces.ICurriculoService;
import br.com.avanti.model.Candidato;
import br.com.avanti.model.Curriculo;
import br.com.avanti.repository.CandidatoRepository;
import br.com.avanti.repository.CurriculoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CurriculoService extends AbstractCrudService<Curriculo, Integer> implements ICurriculoService {

    private final CurriculoRepository curriculoRepository;
    private final CandidatoRepository candidatoRepository;

    public CurriculoService(
            CurriculoRepository curriculoRepository,
            CandidatoRepository candidatoRepository
    ) {
        super(curriculoRepository);
        this.curriculoRepository = curriculoRepository;
        this.candidatoRepository = candidatoRepository;
    }

    @Transactional
    public Curriculo salvar(Curriculo curriculo) {
        if (curriculo.getCaminhoPdf() == null || curriculo.getCaminhoPdf().isBlank()) {
            throw new IllegalArgumentException("O caminho do PDF é obrigatório.");
        }

        Candidato candidatoAssociado = curriculo.getCandidato();
        if (candidatoAssociado == null) {
            throw new IllegalArgumentException("O currículo deve estar associado a um candidato existente.");
        }

        if (candidatoAssociado.getUsuario() == null
                || candidatoAssociado.getUsuario().getId() == null) {
            throw new IllegalArgumentException(
                    "O candidato associado deve possuir um usuário com ID."
            );
        }

        Long candidatoId = candidatoAssociado.getUsuario().getId();
        Candidato candidato = candidatoRepository.findById(candidatoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Não existe candidato com o ID associado ao currículo."
                ));
        curriculo.setCandidato(candidato);

        if (Boolean.TRUE.equals(curriculo.getAtivo())) {
            List<Curriculo> outrosAtivos = curriculoRepository
                    .findByCandidatoUsuarioIdAndAtivoTrue(candidatoId).stream()
                    .filter(outro -> !outro.getId().equals(curriculo.getId()))
                    .toList();
            if (!outrosAtivos.isEmpty()) {
                outrosAtivos.forEach(outro -> outro.setAtivo(false));
                curriculoRepository.saveAllAndFlush(outrosAtivos);
            }
        }

        return curriculoRepository.save(curriculo);
    }

    public List<Curriculo> listarPorCandidato(Long usuarioId) {
        return curriculoRepository.findByCandidatoUsuarioId(usuarioId);
    }

    public List<Curriculo> listarAtivosPorCandidato(Long usuarioId) {
        return curriculoRepository.findByCandidatoUsuarioIdAndAtivoTrue(usuarioId);
    }

}
