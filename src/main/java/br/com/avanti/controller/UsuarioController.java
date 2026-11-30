package br.com.avanti.controller;

import br.com.avanti.dto.UsuarioRequestDTO;
import br.com.avanti.dto.UsuarioResponseDTO;
import br.com.avanti.interfaces.IUsuarioService;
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
@RequestMapping("/api/usuarios")
public class UsuarioController extends AbstractCrudController<Usuario, Long, UsuarioResponseDTO> {

    private final IUsuarioService usuarioService;

    public UsuarioController(IUsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> cadastrar(@Valid @RequestBody UsuarioRequestDTO request) {
        if (request.getSenha() == null || request.getSenha().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A senha é obrigatória no cadastro.");
        }
        Usuario usuario = new Usuario();
        usuario.setNome(request.getNome());
        usuario.setEmail(request.getEmail());
        usuario.setSenha(request.getSenha());
        usuario.setTelefone(request.getTelefone());
        usuario.setCep(request.getCep());
        usuario.setNumero(request.getNumero());
        usuario.setLogradouro(request.getLogradouro());
        usuario.setComplemento(request.getComplemento());

        return criado(usuarioService.salvar(usuario));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioRequestDTO request
    ) {
        Usuario usuario = usuarioService.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        usuario.setNome(request.getNome());
        usuario.setEmail(request.getEmail());
        usuario.setTelefone(request.getTelefone());
        usuario.setCep(request.getCep());
        usuario.setNumero(request.getNumero());
        usuario.setLogradouro(request.getLogradouro());
        usuario.setComplemento(request.getComplemento());
        return atualizado(usuarioService.salvar(usuario));
    }

    @Override
    protected List<Usuario> listarEntidades() {
        return usuarioService.listarTodos();
    }

    @Override
    protected Optional<Usuario> buscarEntidade(Long id) {
        return usuarioService.buscarPorId(id);
    }

    @Override
    protected void excluirEntidade(Long id) {
        usuarioService.excluirPorId(id);
    }

    @Override
    protected UsuarioResponseDTO toResponse(Usuario usuario) {
        UsuarioResponseDTO response = new UsuarioResponseDTO();
        response.setId(usuario.getId());
        response.setNome(usuario.getNome());
        response.setEmail(usuario.getEmail());
        response.setTelefone(usuario.getTelefone());
        response.setCep(usuario.getCep());
        response.setNumero(usuario.getNumero());
        response.setLogradouro(usuario.getLogradouro());
        response.setComplemento(usuario.getComplemento());
        return response;
    }
}
