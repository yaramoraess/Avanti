package br.com.avanti.repository;

import br.com.avanti.model.Candidatura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CandidaturaRepository extends JpaRepository<Candidatura, Integer> {

    List<Candidatura> findByCandidatoUsuarioId(Long usuarioId);

    List<Candidatura> findByVagaEmpresaUsuarioId(Long usuarioId);

    List<Candidatura> findByVagaId(Long vagaId);

    boolean existsByCandidatoUsuarioIdAndVagaId(Long usuarioId, Long vagaId);
}
