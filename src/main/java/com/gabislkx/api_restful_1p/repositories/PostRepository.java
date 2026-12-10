package com.gabislkx.api_restful_1p.repositories;

import com.gabislkx.api_restful_1p.entities.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Integer> {

    long countByUsuarioId(Integer usuarioId);

    List<Post> findByLegenda(String legenda);

    List<Post> findByLegendaContainingIgnoreCase(String legenda);

    @Query("SELECT p FROM Post p WHERE p.usuario.nome = :nome")
    List<Post> buscarPorUsuario(@Param("nome") String nome);
}