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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/candidatos")
public class CandidatoController extends AbstractCrudController<Candidato, Long, CandidatoResponseDTO> {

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
        if (request.getUsuarioId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "usuarioId é obrigatório no cadastro.");
        }
        Optional<Usuario> usuario = usuarioService.buscarPorId(request.getUsuarioId());
        if (usuario.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        Candidato candidato = new Candidato();
        candidato.setUsuario(usuario.get());
        candidato.setDataNascimento(request.getDataNascimento());
        candidato.setObjetivoProfissional(request.getObjetivoProfissional());

        Candidato salvo = candidatoService.salvar(candidato);
        return criado(salvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CandidatoResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody CandidatoRequestDTO request
    ) {
        Candidato candidato = candidatoService.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        candidato.setDataNascimento(request.getDataNascimento());
        candidato.setObjetivoProfissional(request.getObjetivoProfissional());
        return atualizado(candidatoService.salvar(candidato));
    }

    @Override
    protected List<Candidato> listarEntidades() {
        return candidatoService.listarTodos();
    }

    @Override
    protected Optional<Candidato> buscarEntidade(Long id) {
        return candidatoService.buscarPorId(id);
    }

    @Override
    protected void excluirEntidade(Long id) {
        candidatoService.excluirPorId(id);
    }

    @Override
    protected CandidatoResponseDTO toResponse(Candidato candidato) {
        CandidatoResponseDTO response = new CandidatoResponseDTO();
        response.setUsuarioId(candidato.getUsuario().getId());
        response.setDataNascimento(candidato.getDataNascimento());
        response.setObjetivoProfissional(candidato.getObjetivoProfissional());
        return response;
    }
}
