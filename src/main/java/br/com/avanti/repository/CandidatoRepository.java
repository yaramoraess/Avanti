package br.com.avanti.repository;

import br.com.avanti.model.Candidato;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CandidatoRepository extends JpaRepository<Candidato, Long> {

    Optional<Candidato> findByUsuarioEmail(String email);
}
