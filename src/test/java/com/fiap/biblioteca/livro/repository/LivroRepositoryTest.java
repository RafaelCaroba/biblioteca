package com.fiap.biblioteca.livro.repository;

import com.fiap.biblioteca.livro.entity.Livro;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class LivroRepositoryTest {

    @Autowired
    private LivroRepository livroRepository;

    @Test
    void existsByIsbnDeveRetornarTrueQuandoLivroExiste() {
        Livro livro = new Livro("DDD", "Eric Evans", "9780321125217");
        livroRepository.saveAndFlush(livro);

        assertTrue(livroRepository.existsByIsbn("9780321125217"));
    }

    @Test
    void existsByIsbnDeveRetornarFalseQuandoLivroNaoExiste() {
        assertFalse(livroRepository.existsByIsbn("9780321125217"));
    }

    @Test
    void saveDeveLancarExcecaoQuandoIsbnDuplicado() {
        livroRepository.saveAndFlush(new Livro("DDD", "Eric Evans", "9780321125217"));

        assertThrows(
                DataIntegrityViolationException.class,
                () -> livroRepository.saveAndFlush(new Livro("Refactoring", "Martin Fowler", "9780321125217"))
        );
    }

    @Test
    void saveDevePreencherTimestamps() {
        Livro salvo = livroRepository.saveAndFlush(new Livro("DDD", "Eric Evans", "9780321125217"));

        assertNotNull(salvo.getCreatedAt());
        assertNotNull(salvo.getLastUpdatedAt());
    }
}
