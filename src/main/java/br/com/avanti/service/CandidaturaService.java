package br.com.avanti.service;

import br.com.avanti.interfaces.ICandidaturaService;
import br.com.avanti.model.Candidato;
import br.com.avanti.model.Candidatura;
import br.com.avanti.model.Vaga;
import br.com.avanti.repository.CandidatoRepository;
import br.com.avanti.repository.CandidaturaRepository;
import br.com.avanti.repository.VagaRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class CandidaturaService extends AbstractCrudService<Candidatura, Integer> implements ICandidaturaService {

    private final CandidaturaRepository candidaturaRepository;
    private final CandidatoRepository candidatoRepository;
    private final VagaRepository vagaRepository;

    public CandidaturaService(
            CandidaturaRepository candidaturaRepository,
            CandidatoRepository candidatoRepository,
            VagaRepository vagaRepository
    ) {
        super(candidaturaRepository);
        this.candidaturaRepository = candidaturaRepository;
        this.candidatoRepository = candidatoRepository;
        this.vagaRepository = vagaRepository;
    }

    public Candidatura salvar(Candidatura candidatura) {
        if (candidatura.getCandidato() == null) {
            throw new IllegalArgumentException("A candidatura deve estar associada a um candidato.");
        }
        if (candidatura.getVaga() == null) {
            throw new IllegalArgumentException("A candidatura deve estar associada a uma vaga.");
        }

        if (candidatura.getCandidato().getUsuario() == null
                || candidatura.getCandidato().getUsuario().getId() == null) {
            throw new IllegalArgumentException(
                    "O candidato associado deve possuir um usuário com ID."
            );
        }
        Long candidatoId = candidatura.getCandidato().getUsuario().getId();

        if (candidatura.getVaga().getId() == null) {
            throw new IllegalArgumentException("A vaga associada deve possuir um ID.");
        }
        Long vagaId = candidatura.getVaga().getId();

        Candidato candidato = candidatoRepository.findById(candidatoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Não existe candidato com o ID associado à candidatura."
                ));
        Vaga vaga = vagaRepository.findById(vagaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Não existe vaga com o ID associado à candidatura."
                ));

        if (!"ATIVA".equals(vaga.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Não é possível candidatar-se a uma vaga INATIVA."
            );
        }

        if (candidaturaRepository.existsByCandidatoUsuarioIdAndVagaId(candidatoId, vagaId)) {
            throw new IllegalArgumentException("O candidato já se candidatou a esta vaga.");
        }

        candidatura.setCandidato(candidato);
        candidatura.setVaga(vaga);
        return candidaturaRepository.save(candidatura);
    }

    public List<Candidatura> listarPorCandidato(Long usuarioId) {
        return candidaturaRepository.findByCandidatoUsuarioId(usuarioId);
    }

    public List<Candidatura> listarPorVaga(Long usuarioId) {
        return candidaturaRepository.findByVagaEmpresaUsuarioId(usuarioId);
    }

    public Candidatura atualizarStatus(Integer id, String novoStatus) {
        Candidatura candidatura = candidaturaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Candidatura não encontrada."
                ));

        if (!"ENVIADA".equals(novoStatus)
                && !"EM_ANALISE".equals(novoStatus)
                && !"APROVADA".equals(novoStatus)
                && !"REPROVADA".equals(novoStatus)) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Status desconhecido. Use ENVIADA, EM_ANALISE, APROVADA ou REPROVADA."
            );
        }

        boolean transicaoPermitida = ("ENVIADA".equals(candidatura.getStatus())
                && ("EM_ANALISE".equals(novoStatus) || "REPROVADA".equals(novoStatus)))
                || ("EM_ANALISE".equals(candidatura.getStatus())
                && ("APROVADA".equals(novoStatus) || "REPROVADA".equals(novoStatus)));
        if (!transicaoPermitida) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Transição inválida: " + candidatura.getStatus() + " não pode passar para " + novoStatus + "."
            );
        }

        candidatura.setStatus(novoStatus);
        return candidaturaRepository.save(candidatura);
    }

}
