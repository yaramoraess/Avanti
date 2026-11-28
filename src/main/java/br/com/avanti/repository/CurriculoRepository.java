package br.com.avanti.repository;

import br.com.avanti.model.Curriculo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CurriculoRepository extends JpaRepository<Curriculo, Integer> {

    List<Curriculo> findByCandidatoUsuarioId(Long usuarioId);

    List<Curriculo> findByCandidatoUsuarioIdAndAtivoTrue(Long usuarioId);
}
