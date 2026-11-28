package br.com.avanti.controller;

import br.com.avanti.dto.EmpresaRequestDTO;
import br.com.avanti.dto.EmpresaResponseDTO;
import br.com.avanti.interfaces.IEmpresaService;
import br.com.avanti.interfaces.IUsuarioService;
import br.com.avanti.model.Empresa;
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
@RequestMapping("/api/empresas")
public class EmpresaController {

    private final IEmpresaService empresaService;
    private final IUsuarioService usuarioService;

    public EmpresaController(IEmpresaService empresaService, IUsuarioService usuarioService) {
        this.empresaService = empresaService;
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<EmpresaResponseDTO> cadastrar(
            @Valid @RequestBody EmpresaRequestDTO request
    ) {
        var usuario = usuarioService.buscarPorId(request.getUsuarioId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Empresa empresa = new Empresa();
        empresa.setUsuario(usuario);
        empresa.setRazaoSocial(request.getRazaoSocial());
        empresa.setCnpj(request.getCnpj());
        empresa.setDescricao(request.getDescricao());
        Empresa salva = empresaService.salvar(empresa);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(salva));
    }

    @GetMapping
    public ResponseEntity<List<EmpresaResponseDTO>> listarTodas() {
        List<EmpresaResponseDTO> empresas = empresaService.listarTodos().stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(empresas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmpresaResponseDTO> buscarPorId(@PathVariable Long id) {
        return empresaService.buscarPorId(id)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirPorId(@PathVariable Long id) {
        Optional<Empresa> empresa = empresaService.buscarPorId(id);
        if (empresa.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        empresaService.excluirPorId(id);
        return ResponseEntity.noContent().build();
    }

    private EmpresaResponseDTO toResponse(Empresa empresa) {
        EmpresaResponseDTO response = new EmpresaResponseDTO();
        response.setUsuarioId(empresa.getUsuario().getId());
        response.setRazaoSocial(empresa.getRazaoSocial());
        response.setCnpj(empresa.getCnpj());
        response.setDescricao(empresa.getDescricao());
        return response;
    }
}
