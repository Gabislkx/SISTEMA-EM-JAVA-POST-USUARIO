package com.gabislkx.api_restful_1p.services;

import com.gabislkx.api_restful_1p.entities.Post;
import com.gabislkx.api_restful_1p.entities.Usuario;
import com.gabislkx.api_restful_1p.exceptions.NaoEncontradoException;
import com.gabislkx.api_restful_1p.exceptions.RegraNegocioException;
import com.gabislkx.api_restful_1p.repositories.PostRepository;
import com.gabislkx.api_restful_1p.repositories.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostServices {

    private final PostRepository postRepository;
    private final UsuarioRepository usuarioRepository;

    public PostServices(PostRepository postRepository, UsuarioRepository usuarioRepository) {
        this.postRepository = postRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Post> procurarTodos() {
        return postRepository.findAll();
    }

    public Post procurarPorId(Integer id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Post não encontrado com ID: " + id));
    }

    public List<Post> buscarPorLegenda(String legenda) {
        return postRepository.findByLegendaContainingIgnoreCase(legenda);
    }

    public List<Post> buscarPorNomeUsuario(String nome) {
        return postRepository.buscarPorUsuario(nome);
    }

    public Post adicionarPost(Post post) {
        post.setId(null);

        if (post.getUsuario() == null || post.getUsuario().getId() == null) {
            throw new RegraNegocioException("É obrigatório informar o ID do usuário.");
        }

        Usuario autor = usuarioRepository.findById(post.getUsuario().getId())
                .orElseThrow(() -> new NaoEncontradoException("Usuário autor não encontrado com ID: " + post.getUsuario().getId()));

        if (postRepository.countByUsuarioId(autor.getId()) >= 5) {
            throw new RegraNegocioException("Limite atingido: cada usuário pode publicar no máximo 5 posts.");
        }

        validarUrlFoto(post.getFoto());
        post.setUsuario(autor);
        return postRepository.save(post);
    }

    public Post editaPost(Integer id, Post postAtualizado) {
        Post atual = procurarPorId(id);
        validarUrlFoto(postAtualizado.getFoto());

        atual.setLegenda(postAtualizado.getLegenda());
        atual.setFoto(postAtualizado.getFoto());
        return postRepository.save(atual);
    }

    public Post atualizarParcialPost(Integer id, Post postAtualizado) {
        Post atual = procurarPorId(id);

        String legenda;
        if (postAtualizado.getLegenda() != null && !postAtualizado.getLegenda().isBlank()) {
            if (postAtualizado.getLegenda().length() > 280) {
                throw new RegraNegocioException("A legenda deve ter no máximo 280 caracteres.");
            }
            legenda = postAtualizado.getLegenda();
        } else {
            legenda = atual.getLegenda();
        }
        atual.setLegenda(legenda);

        String foto;
        if (postAtualizado.getFoto() != null && !postAtualizado.getFoto().isBlank()) {
            validarUrlFoto(postAtualizado.getFoto());
            foto = postAtualizado.getFoto();
        } else {
            foto = atual.getFoto();
        }
        atual.setFoto(foto);

        return postRepository.save(atual);
    }

    public void excluirPost(Integer id) {
        Post atual = procurarPorId(id);
        postRepository.delete(atual);
    }

    private void validarUrlFoto(String url) {
        if (url == null || (!url.startsWith("http://") && !url.startsWith("https://"))) {
            throw new RegraNegocioException("A foto deve ser uma URL válida iniciada com http:// ou https://");
        }
    }
}