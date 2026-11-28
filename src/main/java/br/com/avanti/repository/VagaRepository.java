package br.com.avanti.repository;

import br.com.avanti.model.Vaga;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VagaRepository extends JpaRepository<Vaga, Long> {

    List<Vaga> findByStatus(String status);

    List<Vaga> findByEmpresaUsuarioId(Long usuarioId);
}
