package com.gabislkx.api_restful_1p.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "A legenda é obrigatória")
    @Size(max = 280, message = "A legenda deve ter no máximo 280 caracteres")
    @Column(nullable = false, length = 280)
    private String legenda;

    @NotBlank(message = "A URL da foto é obrigatória")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String foto;

    @NotNull(message = "O usuário autor do post é obrigatório")
    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    public Post() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getLegenda() { return legenda; }
    public void setLegenda(String legenda) { this.legenda = legenda; }

    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = foto; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
}