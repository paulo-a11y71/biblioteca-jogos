package br.com.bibliotecajogos.controller;

import br.com.bibliotecajogos.model.AtualizarBibliotecaRequest;
import br.com.bibliotecajogos.model.BibliotecaItem;
import br.com.bibliotecajogos.model.StatusJogo;
import br.com.bibliotecajogos.service.BibliotecaService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api")
public class BibliotecaController {

    private final BibliotecaService service;

    public BibliotecaController(BibliotecaService service) {
        this.service = service;
    }

    @GetMapping("/usuarios/{usuarioId}/biblioteca")
    public List<BibliotecaItem> listarPorUsuario(@PathVariable Long usuarioId,
                                                 @RequestParam(required = false) StatusJogo status) {
        return service.listarPorUsuario(usuarioId, status);
    }

    @GetMapping("/biblioteca/{id}")
    public BibliotecaItem buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping("/biblioteca")
    public ResponseEntity<BibliotecaItem> adicionar(@Valid @RequestBody BibliotecaItem request) {
        BibliotecaItem criado = service.adicionar(request);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(uri).body(criado);
    }

    @PutMapping("/biblioteca/{id}")
    public BibliotecaItem atualizar(@PathVariable Long id, @Valid @RequestBody AtualizarBibliotecaRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/biblioteca/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
