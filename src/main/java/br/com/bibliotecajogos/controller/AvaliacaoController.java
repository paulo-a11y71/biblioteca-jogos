package br.com.bibliotecajogos.controller;

import br.com.bibliotecajogos.model.AtualizarAvaliacaoRequest;
import br.com.bibliotecajogos.model.Avaliacao;
import br.com.bibliotecajogos.model.ResumoAvaliacoes;
import br.com.bibliotecajogos.service.AvaliacaoService;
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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api")
public class AvaliacaoController {

    private final AvaliacaoService service;

    public AvaliacaoController(AvaliacaoService service) {
        this.service = service;
    }

    @GetMapping("/jogos/{jogoId}/avaliacoes")
    public List<Avaliacao> listarPorJogo(@PathVariable Long jogoId) {
        return service.listarPorJogo(jogoId);
    }

    @GetMapping("/jogos/{jogoId}/avaliacoes/resumo")
    public ResumoAvaliacoes resumo(@PathVariable Long jogoId) {
        return service.resumo(jogoId);
    }

    @GetMapping("/avaliacoes/{id}")
    public Avaliacao buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping("/avaliacoes")
    public ResponseEntity<Avaliacao> criar(@Valid @RequestBody Avaliacao request) {
        Avaliacao criada = service.criar(request);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(uri).body(criada);
    }

    @PutMapping("/avaliacoes/{id}")
    public Avaliacao atualizar(@PathVariable Long id, @Valid @RequestBody AtualizarAvaliacaoRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/avaliacoes/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
