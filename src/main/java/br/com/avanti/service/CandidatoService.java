package br.com.avanti.service;

import br.com.avanti.interfaces.ICandidatoService;
import br.com.avanti.model.Candidato;
import br.com.avanti.model.Usuario;
import br.com.avanti.repository.CandidatoRepository;
import br.com.avanti.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CandidatoService extends AbstractCrudService<Candidato, Long> implements ICandidatoService {

    private final CandidatoRepository candidatoRepository;
    private final UsuarioRepository usuarioRepository;

    public CandidatoService(
            CandidatoRepository candidatoRepository,
            UsuarioRepository usuarioRepository
    ) {
        super(candidatoRepository);
        this.candidatoRepository = candidatoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public Candidato salvar(Candidato candidato) {
        if (candidato.getUsuario() == null || candidato.getUsuario().getId() == null) {
            throw new IllegalArgumentException("O candidato deve estar associado a um usuário existente.");
        }

        Usuario usuario = usuarioRepository.findById(candidato.getUsuario().getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Não existe usuário com o ID associado ao candidato."
                ));
        candidato.setUsuario(usuario);
        return candidatoRepository.save(candidato);
    }

    public Optional<Candidato> buscarPorEmailUsuario(String email) {
        return candidatoRepository.findByUsuarioEmail(email);
    }

}
