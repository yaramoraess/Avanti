package br.com.avanti.controller;

import br.com.avanti.dto.VagaRequestDTO;
import br.com.avanti.dto.VagaResponseDTO;
import br.com.avanti.interfaces.IEmpresaService;
import br.com.avanti.interfaces.IVagaService;
import br.com.avanti.model.Empresa;
import br.com.avanti.model.Vaga;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/vagas")
public class VagaController extends AbstractCrudController<Vaga, Long, VagaResponseDTO> {

    private final IVagaService vagaService;
    private final IEmpresaService empresaService;

    public VagaController(IVagaService vagaService, IEmpresaService empresaService) {
        this.vagaService = vagaService;
        this.empresaService = empresaService;
    }

    @PostMapping
    public ResponseEntity<VagaResponseDTO> cadastrar(@Valid @RequestBody VagaRequestDTO request) {
        if (request.getEmpresaUsuarioId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "empresaUsuarioId é obrigatório no cadastro.");
        }
        Optional<Empresa> empresa = empresaService.buscarPorId(request.getEmpresaUsuarioId());
        if (empresa.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        Vaga vaga = new Vaga();
        vaga.setTitulo(request.getTitulo());
        vaga.setDescricao(request.getDescricao());
        vaga.setAreaAtuacao(request.getAreaAtuacao());
        vaga.setLocalizacao(request.getLocalizacao());
        vaga.setTipoContrato(request.getTipoContrato());
        vaga.setSalario(request.getSalario());
        vaga.setStatus(request.getStatus() == null ? "ATIVA" : request.getStatus());
        vaga.setEmpresa(empresa.get());

        Vaga salva = vagaService.salvar(vaga);
        return criado(salva);
    }

    @PutMapping("/{id}")
    public ResponseEntity<VagaResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody VagaRequestDTO request
    ) {
        Vaga vaga = vagaService.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        vaga.setTitulo(request.getTitulo());
        vaga.setDescricao(request.getDescricao());
        vaga.setAreaAtuacao(request.getAreaAtuacao());
        vaga.setLocalizacao(request.getLocalizacao());
        vaga.setTipoContrato(request.getTipoContrato());
        vaga.setSalario(request.getSalario());
        return atualizado(vagaService.salvar(vaga));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<VagaResponseDTO> atualizarStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        Vaga vaga = vagaService.atualizarStatus(id, body.get("status"));
        return atualizado(vaga);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<VagaResponseDTO>> listarPorStatus(@PathVariable String status) {
        List<VagaResponseDTO> vagas = vagaService.listarPorStatus(status).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(vagas);
    }

    @GetMapping("/empresa/{usuarioId}")
    public ResponseEntity<List<VagaResponseDTO>> listarPorEmpresa(@PathVariable Long usuarioId) {
        List<VagaResponseDTO> vagas = vagaService.listarPorEmpresa(usuarioId).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(vagas);
    }

    @Override
    protected List<Vaga> listarEntidades() {
        return vagaService.listarTodos();
    }

    @Override
    protected Optional<Vaga> buscarEntidade(Long id) {
        return vagaService.buscarPorId(id);
    }

    @Override
    protected void excluirEntidade(Long id) {
        vagaService.excluirPorId(id);
    }

    @Override
    protected VagaResponseDTO toResponse(Vaga vaga) {
        VagaResponseDTO response = new VagaResponseDTO();
        response.setId(vaga.getId());
        response.setTitulo(vaga.getTitulo());
        response.setDescricao(vaga.getDescricao());
        response.setAreaAtuacao(vaga.getAreaAtuacao());
        response.setLocalizacao(vaga.getLocalizacao());
        response.setTipoContrato(vaga.getTipoContrato());
        response.setSalario(vaga.getSalario());
        response.setStatus(vaga.getStatus());
        response.setEmpresaUsuarioId(vaga.getEmpresa().getUsuario().getId());
        return response;
    }
}
