package br.com.avanti.service;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public abstract class AbstractCrudService<T, ID> {

    protected final JpaRepository<T, ID> crudRepository;

    protected AbstractCrudService(JpaRepository<T, ID> crudRepository) {
        this.crudRepository = crudRepository;
    }

    public List<T> listarTodos() {
        return crudRepository.findAll();
    }

    public Optional<T> buscarPorId(ID id) {
        return crudRepository.findById(id);
    }

    public void excluirPorId(ID id) {
        crudRepository.deleteById(id);
    }
}
