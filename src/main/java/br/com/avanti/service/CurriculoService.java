package br.com.avanti.service;

import br.com.avanti.interfaces.ICurriculoService;
import br.com.avanti.model.Candidato;
import br.com.avanti.model.Curriculo;
import br.com.avanti.repository.CandidatoRepository;
import br.com.avanti.repository.CurriculoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CurriculoService implements ICurriculoService {

    private final CurriculoRepository curriculoRepository;
    private final CandidatoRepository candidatoRepository;

    public CurriculoService(
            CurriculoRepository curriculoRepository,
            CandidatoRepository candidatoRepository
    ) {
        this.curriculoRepository = curriculoRepository;
        this.candidatoRepository = candidatoRepository;
    }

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
        return curriculoRepository.save(curriculo);
    }

    public List<Curriculo> listarTodos() {
        return curriculoRepository.findAll();
    }

    public Optional<Curriculo> buscarPorId(Integer id) {
        return curriculoRepository.findById(id);
    }

    public List<Curriculo> listarPorCandidato(Long usuarioId) {
        return curriculoRepository.findByCandidatoUsuarioId(usuarioId);
    }

    public List<Curriculo> listarAtivosPorCandidato(Long usuarioId) {
        return curriculoRepository.findByCandidatoUsuarioIdAndAtivoTrue(usuarioId);
    }

    public void excluirPorId(Integer id) {
        curriculoRepository.deleteById(id);
    }
}
