package br.com.avanti.controller;

import br.com.avanti.dto.EmpresaRequestDTO;
import br.com.avanti.dto.EmpresaResponseDTO;
import br.com.avanti.interfaces.IEmpresaService;
import br.com.avanti.interfaces.IUsuarioService;
import br.com.avanti.model.Empresa;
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
@RequestMapping("/api/empresas")
public class EmpresaController extends AbstractCrudController<Empresa, Long, EmpresaResponseDTO> {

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
        if (request.getUsuarioId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "usuarioId é obrigatório no cadastro.");
        }
        var usuario = usuarioService.buscarPorId(request.getUsuarioId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Empresa empresa = new Empresa();
        empresa.setUsuario(usuario);
        empresa.setRazaoSocial(request.getRazaoSocial());
        empresa.setCnpj(request.getCnpj());
        empresa.setDescricao(request.getDescricao());
        Empresa salva = empresaService.salvar(empresa);
        return criado(salva);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmpresaResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody EmpresaRequestDTO request
    ) {
        Empresa empresa = empresaService.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        empresa.setRazaoSocial(request.getRazaoSocial());
        empresa.setCnpj(request.getCnpj());
        empresa.setDescricao(request.getDescricao());
        return atualizado(empresaService.salvar(empresa));
    }

    @Override
    protected List<Empresa> listarEntidades() {
        return empresaService.listarTodos();
    }

    @Override
    protected Optional<Empresa> buscarEntidade(Long id) {
        return empresaService.buscarPorId(id);
    }

    @Override
    protected void excluirEntidade(Long id) {
        empresaService.excluirPorId(id);
    }

    @Override
    protected EmpresaResponseDTO toResponse(Empresa empresa) {
        EmpresaResponseDTO response = new EmpresaResponseDTO();
        response.setUsuarioId(empresa.getUsuario().getId());
        response.setRazaoSocial(empresa.getRazaoSocial());
        response.setCnpj(empresa.getCnpj());
        response.setDescricao(empresa.getDescricao());
        return response;
    }
}
