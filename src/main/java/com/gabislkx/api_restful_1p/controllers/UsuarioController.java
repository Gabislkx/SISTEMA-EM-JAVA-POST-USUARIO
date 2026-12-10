package com.gabislkx.api_restful_1p.controllers;

import com.gabislkx.api_restful_1p.entities.Usuario;
import com.gabislkx.api_restful_1p.services.UsuarioServices;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuario")
@Tag(name = "Usuários", description = "Operações de gerenciamento de usuários e perfis de acesso")
public class UsuarioController {

    private final UsuarioServices service;

    public UsuarioController(UsuarioServices service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar todos os usuários", description = "Retorna a lista de usuários cadastrados sem expor as senhas.")
    public ResponseEntity<List<Usuario>> procuraTodos() {
        return ResponseEntity.ok(service.procurarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar usuário por ID", description = "Busca um usuário específico pelo seu identificador.")
    public ResponseEntity<Usuario> procuraPorId(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(service.procuraPorId(id));
    }

    @PostMapping
    @Operation(summary = "Cadastrar novo usuário", description = "Cria um usuário com senha criptografada em BCrypt. Endpoint público.")
    public ResponseEntity<Usuario> adicionaUsuario(@Valid @RequestBody Usuario usuario) {
        Usuario salvo = service.adicionaUsuario(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar usuário completo", description = "Substitui todos os dados de um usuário existente.")
    public ResponseEntity<Usuario> editaUsuario(@PathVariable("id") Integer id, @Valid @RequestBody Usuario usuario) {
        return ResponseEntity.ok(service.editaUsuario(id, usuario));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Atualizar usuário parcialmente", description = "Atualiza apenas os campos enviados, preservando os demais.")
    public ResponseEntity<Usuario> atualizaParcialUsuario(@PathVariable("id") Integer id, @RequestBody Usuario usuario) {
        return ResponseEntity.ok(service.atualizaUsuario(id, usuario));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir usuário", description = "Remove um usuário do sistema. Requer perfil ROLE_ADMIN.")
    public ResponseEntity<Void> excluiUsuario(@PathVariable("id") Integer id) {
        service.excluiUsuario(id);
        return ResponseEntity.noContent().build();
    }
}