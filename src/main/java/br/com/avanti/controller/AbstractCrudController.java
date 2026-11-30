package br.com.avanti.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

public abstract class AbstractCrudController<T, ID, R> {

    @GetMapping
    public ResponseEntity<List<R>> listarTodos() {
        return ResponseEntity.ok(listarEntidades().stream().map(this::toResponse).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<R> buscarPorId(@PathVariable ID id) {
        return buscarEntidade(id)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirPorId(@PathVariable ID id) {
        if (buscarEntidade(id).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        excluirEntidade(id);
        return ResponseEntity.noContent().build();
    }

    protected ResponseEntity<R> criado(T entidade) {
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(entidade));
    }

    protected ResponseEntity<R> atualizado(T entidade) {
        return ResponseEntity.ok(toResponse(entidade));
    }

    protected abstract List<T> listarEntidades();

    protected abstract Optional<T> buscarEntidade(ID id);

    protected abstract void excluirEntidade(ID id);

    protected abstract R toResponse(T entidade);
}
