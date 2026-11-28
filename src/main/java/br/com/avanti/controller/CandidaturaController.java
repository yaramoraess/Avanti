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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/candidaturas")
public class CandidaturaController {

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
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(salva));
    }

    @GetMapping
    public ResponseEntity<List<CandidaturaResponseDTO>> listarTodas() {
        List<CandidaturaResponseDTO> candidaturas = candidaturaService.listarTodas().stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(candidaturas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CandidaturaResponseDTO> buscarPorId(@PathVariable Integer id) {
        return candidaturaService.buscarPorId(id)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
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

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirPorId(@PathVariable Integer id) {
        Optional<Candidatura> candidatura = candidaturaService.buscarPorId(id);
        if (candidatura.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        candidaturaService.excluirPorId(id);
        return ResponseEntity.noContent().build();
    }

    private CandidaturaResponseDTO toResponse(Candidatura candidatura) {
        CandidaturaResponseDTO response = new CandidaturaResponseDTO();
        response.setId(candidatura.getId());
        response.setCandidatoUsuarioId(candidatura.getCandidato().getUsuario().getId());
        response.setVagaId(candidatura.getVaga().getId());
        response.setDataCandidatura(candidatura.getDataCandidatura());
        response.setStatus(candidatura.getStatus());
        return response;
    }
}
