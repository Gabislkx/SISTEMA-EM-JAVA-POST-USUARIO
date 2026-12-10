package com.gabislkx.api_restful_1p.controllers;

import com.gabislkx.api_restful_1p.entities.Post;
import com.gabislkx.api_restful_1p.services.PostServices;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/Post")
@Tag(name = "Posts", description = "Operações de publicação, consulta, edição e exclusão de posts")
public class PostController {

    private final PostServices services;

    public PostController(PostServices services) {
        this.services = services;
    }

    @GetMapping
    @Operation(summary = "Listar todos os posts", description = "Retorna todos os posts cadastrados com seus respectivos autores.")
    public ResponseEntity<List<Post>> procuraTodos() {
        return ResponseEntity.ok(services.procurarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar post por ID", description = "Busca uma publicação específica pelo seu ID.")
    public ResponseEntity<Post> procuraPorId(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(services.procurarPorId(id));
    }

    @GetMapping("/buscar/legenda")
    @Operation(summary = "Buscar posts por legenda", description = "Filtra posts que contenham o texto informado na legenda.")
    public ResponseEntity<List<Post>> buscarPorLegenda(@RequestParam("legenda") String legenda) {
        return ResponseEntity.ok(services.buscarPorLegenda(legenda));
    }

    @GetMapping("/buscar/usuario")
    @Operation(summary = "Buscar posts por nome do usuário", description = "Retorna todos os posts publicados por um usuário específico.")
    public ResponseEntity<List<Post>> buscarPorUsuario(@RequestParam("nome") String nome) {
        return ResponseEntity.ok(services.buscarPorNomeUsuario(nome));
    }

    @PostMapping
    @Operation(summary = "Criar novo post", description = "Publica um novo post vinculado a um usuário existente (máximo de 5 posts por usuário).")
    public ResponseEntity<Post> adicionaPost(@Valid @RequestBody Post post) {
        Post salvo = services.adicionarPost(post);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar post completo", description = "Atualiza legenda e URL da foto de um post existente.")
    public ResponseEntity<Post> editaPost(@PathVariable("id") Integer id, @Valid @RequestBody Post post) {
        return ResponseEntity.ok(services.editaPost(id, post));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Atualizar post parcialmente", description = "Atualiza apenas legenda ou foto, mantendo os campos não enviados intactos.")
    public ResponseEntity<Post> atualizaParcialPost(@PathVariable("id") Integer id, @RequestBody Post post) {
        return ResponseEntity.ok(services.atualizarParcialPost(id, post));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir post", description = "Remove uma publicação pelo seu ID.")
    public ResponseEntity<Void> excluiPost(@PathVariable("id") Integer id) {
        services.excluirPost(id);
        return ResponseEntity.noContent().build();
    }
}