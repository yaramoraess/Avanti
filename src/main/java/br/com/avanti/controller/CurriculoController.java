package br.com.avanti.controller;

import br.com.avanti.dto.CurriculoRequestDTO;
import br.com.avanti.dto.CurriculoResponseDTO;
import br.com.avanti.interfaces.ICandidatoService;
import br.com.avanti.interfaces.ICurriculoService;
import br.com.avanti.model.Candidato;
import br.com.avanti.model.Curriculo;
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
@RequestMapping("/api/curriculos")
public class CurriculoController {

    private final ICurriculoService curriculoService;
    private final ICandidatoService candidatoService;

    public CurriculoController(ICurriculoService curriculoService, ICandidatoService candidatoService) {
        this.curriculoService = curriculoService;
        this.candidatoService = candidatoService;
    }

    @PostMapping
    public ResponseEntity<CurriculoResponseDTO> cadastrar(
            @Valid @RequestBody CurriculoRequestDTO request
    ) {
        Optional<Candidato> candidato = candidatoService.buscarPorId(request.getCandidatoUsuarioId());
        if (candidato.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        Curriculo curriculo = new Curriculo();
        curriculo.setCandidato(candidato.get());
        curriculo.setCaminhoPdf(request.getCaminhoPdf());
        curriculo.setResumoProfissional(request.getResumoProfissional());
        if (request.getAtivo() != null) {
            curriculo.setAtivo(request.getAtivo());
        }

        Curriculo salvo = curriculoService.salvar(curriculo);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(salvo));
    }

    @GetMapping
    public ResponseEntity<List<CurriculoResponseDTO>> listarTodos() {
        List<CurriculoResponseDTO> curriculos = curriculoService.listarTodos().stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(curriculos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CurriculoResponseDTO> buscarPorId(@PathVariable Integer id) {
        return curriculoService.buscarPorId(id)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/candidato/{usuarioId}")
    public ResponseEntity<List<CurriculoResponseDTO>> listarPorCandidato(
            @PathVariable Long usuarioId
    ) {
        List<CurriculoResponseDTO> curriculos = curriculoService.listarPorCandidato(usuarioId).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(curriculos);
    }

    @GetMapping("/candidato/{usuarioId}/ativos")
    public ResponseEntity<List<CurriculoResponseDTO>> listarAtivosPorCandidato(
            @PathVariable Long usuarioId
    ) {
        List<CurriculoResponseDTO> curriculos =
                curriculoService.listarAtivosPorCandidato(usuarioId).stream()
                        .map(this::toResponse)
                        .toList();
        return ResponseEntity.ok(curriculos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirPorId(@PathVariable Integer id) {
        Optional<Curriculo> curriculo = curriculoService.buscarPorId(id);
        if (curriculo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        curriculoService.excluirPorId(id);
        return ResponseEntity.noContent().build();
    }

    private CurriculoResponseDTO toResponse(Curriculo curriculo) {
        CurriculoResponseDTO response = new CurriculoResponseDTO();
        response.setId(curriculo.getId());
        response.setCandidatoUsuarioId(curriculo.getCandidato().getUsuario().getId());
        response.setCaminhoPdf(curriculo.getCaminhoPdf());
        response.setResumoProfissional(curriculo.getResumoProfissional());
        response.setAtivo(curriculo.getAtivo());
        response.setDataCadastro(curriculo.getDataCadastro());
        return response;
    }
}
