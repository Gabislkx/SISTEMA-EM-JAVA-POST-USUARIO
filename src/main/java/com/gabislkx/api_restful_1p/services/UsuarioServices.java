package com.gabislkx.api_restful_1p.services;

import com.gabislkx.api_restful_1p.entities.Perfil;
import com.gabislkx.api_restful_1p.entities.Usuario;
import com.gabislkx.api_restful_1p.exceptions.NaoEncontradoException;
import com.gabislkx.api_restful_1p.exceptions.RegraNegocioException;
import com.gabislkx.api_restful_1p.repositories.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioServices {
    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServices(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> procurarTodos() {
        return repository.findAll();
    }

    public Usuario procuraPorId(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Usuário não encontrado com ID: " + id));
    }

    public Usuario adicionaUsuario(Usuario usuario) {
        usuario.setId(null);
        validarUsuario(usuario);

        if (repository.existsByEmail(usuario.getEmail())) {
            throw new RegraNegocioException("Este e-mail já está cadastrado.");
        }
        if (usuario.getPerfil() == null) {
            usuario.setPerfil(Perfil.ROLE_USER);
        }
        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        return repository.save(usuario);
    }

    public Usuario editaUsuario(Integer id, Usuario usuario) {
        Usuario atual = procuraPorId(id);
        validarUsuario(usuario);

        if (repository.existsByEmailAndIdNot(usuario.getEmail(), id)) {
            throw new RegraNegocioException("Este e-mail já está cadastrado.");
        }

        atual.setNome(usuario.getNome());
        atual.setEmail(usuario.getEmail());
        atual.setFotoPerfil(usuario.getFotoPerfil());
        atual.setSenha(passwordEncoder.encode(usuario.getSenha()));

        if (usuario.getPerfil() != null) {
            atual.setPerfil(usuario.getPerfil());
        }

        return repository.save(atual);
    }

    public Usuario atualizaUsuario(Integer id, Usuario usuario) {
        Usuario atual = procuraPorId(id);

        String nome;
        if (usuario.getNome() != null) {
            nome = usuario.getNome();
        } else {
            nome = atual.getNome();
        }
        atual.setNome(nome);

        String email;
        if (usuario.getEmail() != null) {
            email = usuario.getEmail();
        } else {
            email = atual.getEmail();
        }
        atual.setEmail(email);

        String fotoPerfil;
        if (usuario.getFotoPerfil() != null) {
            fotoPerfil = usuario.getFotoPerfil();
        } else {
            fotoPerfil = atual.getFotoPerfil();
        }
        atual.setFotoPerfil(fotoPerfil);

        if (usuario.getSenha() != null) {
            if (usuario.getSenha().isBlank() || usuario.getSenha().length() < 6) {
                throw new RegraNegocioException("A senha deve possuir pelo menos 6 caracteres.");
            }
            atual.setSenha(passwordEncoder.encode(usuario.getSenha()));
        }

        Perfil perfil;
        if (usuario.getPerfil() != null) {
            perfil = usuario.getPerfil();
        } else {
            perfil = atual.getPerfil();
        }
        atual.setPerfil(perfil);

        validarUsuario(atual);

        if (repository.existsByEmailAndIdNot(atual.getEmail(), id)) {
            throw new RegraNegocioException("Este e-mail já está cadastrado.");
        }

        return repository.save(atual);
    }

    public void excluiUsuario(Integer id) {
        Usuario usuario = procuraPorId(id);
        repository.delete(usuario);
    }

    private void validarUsuario(Usuario usuario) {
        if (usuario.getNome() == null || usuario.getNome().isBlank()) {
            throw new RegraNegocioException("O nome do usuario é obrigatório.");
        }
        if (usuario.getNome().length() > 100) {
            throw new RegraNegocioException("O nome deve possuir no máximo 100 caracteres.");
        }
        if (usuario.getEmail() == null || !usuario.getEmail().contains("@")) {
            throw new RegraNegocioException("Informe um e-mail válido.");
        }
        if (usuario.getSenha() == null || usuario.getSenha().isBlank() || usuario.getSenha().length() < 6) {
            throw new RegraNegocioException("A senha deve possuir pelo menos 6 caracteres.");
        }
    }
}