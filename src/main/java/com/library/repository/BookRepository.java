package com.library.repository;

import com.library.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {

    Optional<Book> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);

    // Checks uniqueness excluding the book being updated
    boolean existsByIsbnAndIdNot(String isbn, Long id);

    // Bypasses @SQLRestriction to find soft-deleted books too
    @Query("SELECT b FROM Book b WHERE b.id = :id")
    Optional<Book> findByIdIncludingDeleted(Long id);

    @Modifying
    @Query("UPDATE Book b SET b.deleted = true WHERE b.id = :id")
    void softDeleteById(Long id);
}
