package com.fiap.biblioteca.livro.entity;

import com.fiap.biblioteca.livro.dto.CreateLivroRequest;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String titulo;

    private String autor;

    @Column(unique = true)
    private String isbn;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant lastUpdatedAt;

    public Livro(String titulo, String autor, String isbn) {
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
    }

    public Livro() {}

    public static Livro fromDto(CreateLivroRequest dto) {
        return new Livro(
                dto.titulo(),
                dto.autor(),
                dto.isbn()
        );
    }
}
