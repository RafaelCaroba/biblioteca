package com.fiap.biblioteca.livro.repository;

import com.fiap.biblioteca.livro.entity.Livro;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.Optional;

@Repository
public interface LivroRepository extends JpaRepository<Livro, UUID>, JpaSpecificationExecutor<Livro> {

   boolean existsByIsbn(String isbn);

   @Lock(LockModeType.PESSIMISTIC_WRITE)
   @Query("select l from Livro l where l.id = :id")
   Optional<Livro> findByIdForUpdate(@Param("id") UUID id);
}
