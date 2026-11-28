package br.com.avanti.controller;

import br.com.avanti.dto.CandidatoRequestDTO;
import br.com.avanti.dto.CandidatoResponseDTO;
import br.com.avanti.interfaces.ICandidatoService;
import br.com.avanti.interfaces.IUsuarioService;
import br.com.avanti.model.Candidato;
import br.com.avanti.model.Usuario;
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
@RequestMapping("/api/candidatos")
public class CandidatoController {

    private final ICandidatoService candidatoService;
    private final IUsuarioService usuarioService;

    public CandidatoController(ICandidatoService candidatoService, IUsuarioService usuarioService) {
        this.candidatoService = candidatoService;
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<CandidatoResponseDTO> cadastrar(
            @Valid @RequestBody CandidatoRequestDTO request
    ) {
        Optional<Usuario> usuario = usuarioService.buscarPorId(request.getUsuarioId());
        if (usuario.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        Candidato candidato = new Candidato();
        candidato.setUsuario(usuario.get());
        candidato.setDataNascimento(request.getDataNascimento());
        candidato.setObjetivoProfissional(request.getObjetivoProfissional());

        Candidato salvo = candidatoService.salvar(candidato);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(salvo));
    }

    @GetMapping
    public ResponseEntity<List<CandidatoResponseDTO>> listarTodos() {
        List<CandidatoResponseDTO> candidatos = candidatoService.listarTodos().stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(candidatos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CandidatoResponseDTO> buscarPorId(@PathVariable Long id) {
        return candidatoService.buscarPorId(id)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirPorId(@PathVariable Long id) {
        Optional<Candidato> candidato = candidatoService.buscarPorId(id);
        if (candidato.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        candidatoService.excluirPorId(id);
        return ResponseEntity.noContent().build();
    }

    private CandidatoResponseDTO toResponse(Candidato candidato) {
        CandidatoResponseDTO response = new CandidatoResponseDTO();
        response.setUsuarioId(candidato.getUsuario().getId());
        response.setDataNascimento(candidato.getDataNascimento());
        response.setObjetivoProfissional(candidato.getObjetivoProfissional());
        return response;
    }
}
