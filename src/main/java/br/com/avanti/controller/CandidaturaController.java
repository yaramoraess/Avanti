package br.com.avanti.controller;

import br.com.avanti.dto.CandidaturaRequestDTO;
import br.com.avanti.dto.CandidaturaResponseDTO;
import br.com.avanti.interfaces.ICandidatoService;
import br.com.avanti.interfaces.ICandidaturaService;
import br.com.avanti.interfaces.IVagaService;
import br.com.avanti.model.Candidato;
import br.com.avanti.model.Candidatura;
import br.com.avanti.model.Vaga;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/candidaturas")
public class CandidaturaController extends AbstractCrudController<Candidatura, Integer, CandidaturaResponseDTO> {

    private final ICandidaturaService candidaturaService;
    private final ICandidatoService candidatoService;
    private final IVagaService vagaService;

    public CandidaturaController(
            ICandidaturaService candidaturaService,
            ICandidatoService candidatoService,
            IVagaService vagaService
    ) {
        this.candidaturaService = candidaturaService;
        this.candidatoService = candidatoService;
        this.vagaService = vagaService;
    }

    @PostMapping
    public ResponseEntity<CandidaturaResponseDTO> cadastrar(
            @Valid @RequestBody CandidaturaRequestDTO request
    ) {
        Optional<Candidato> candidato = candidatoService.buscarPorId(request.getCandidatoUsuarioId());
        if (candidato.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        Optional<Vaga> vaga = vagaService.buscarPorId(request.getVagaId());
        if (vaga.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        Candidatura candidatura = new Candidatura();
        candidatura.setCandidato(candidato.get());
        candidatura.setVaga(vaga.get());

        Candidatura salva = candidaturaService.salvar(candidatura);
        return criado(salva);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<CandidaturaResponseDTO> atualizarStatus(
            @PathVariable Integer id,
            @RequestBody Map<String, String> body
    ) {
        String status = body.get("status");
        Candidatura atualizada = candidaturaService.atualizarStatus(id, status);
        return atualizado(atualizada);
    }

    @GetMapping("/candidato/{usuarioId}")
    public ResponseEntity<List<CandidaturaResponseDTO>> listarPorCandidato(
            @PathVariable Long usuarioId
    ) {
        List<CandidaturaResponseDTO> candidaturas =
                candidaturaService.listarPorCandidato(usuarioId).stream()
                        .map(this::toResponse)
                        .toList();
        return ResponseEntity.ok(candidaturas);
    }

    @GetMapping("/empresa/{usuarioId}")
    public ResponseEntity<List<CandidaturaResponseDTO>> listarPorEmpresa(
            @PathVariable Long usuarioId
    ) {
        List<CandidaturaResponseDTO> candidaturas =
                candidaturaService.listarPorVaga(usuarioId).stream()
                        .map(this::toResponse)
                        .toList();
        return ResponseEntity.ok(candidaturas);
    }

    @Override
    protected List<Candidatura> listarEntidades() {
        return candidaturaService.listarTodos();
    }

    @Override
    protected Optional<Candidatura> buscarEntidade(Integer id) {
        return candidaturaService.buscarPorId(id);
    }

    @Override
    protected void excluirEntidade(Integer id) {
        candidaturaService.excluirPorId(id);
    }

    @Override
    protected CandidaturaResponseDTO toResponse(Candidatura candidatura) {
        CandidaturaResponseDTO response = new CandidaturaResponseDTO();
        response.setId(candidatura.getId());
        response.setCandidatoUsuarioId(candidatura.getCandidato().getUsuario().getId());
        response.setVagaId(candidatura.getVaga().getId());
        response.setDataCandidatura(candidatura.getDataCandidatura());
        response.setStatus(candidatura.getStatus());
        return response;
    }
}
