package com.library.repository;

import com.library.entity.Book;
import com.library.entity.Book.BookCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("BookRepository Tests")
class BookRepositoryTest {

    @Autowired BookRepository bookRepository;

    private Book savedBook;

    @BeforeEach
    void setUp() {
        savedBook = bookRepository.save(Book.builder()
                .title("Clean Code").author("Robert C. Martin")
                .isbn("978-0132350884").totalCopies(5).availableCopies(5)
                .category(BookCategory.TECHNOLOGY).deleted(false)
                .build());
    }

    @Test
    @DisplayName("findByIsbn should return book when ISBN matches")
    void findByIsbn_shouldReturnBook() {
        Optional<Book> result = bookRepository.findByIsbn("978-0132350884");

        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("Clean Code");
    }

    @Test
    @DisplayName("findByIsbn should return empty when ISBN not found")
    void findByIsbn_shouldReturnEmpty_whenNotFound() {
        Optional<Book> result = bookRepository.findByIsbn("000-0000000000");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("existsByIsbn should return true when ISBN exists")
    void existsByIsbn_shouldReturnTrue() {
        assertThat(bookRepository.existsByIsbn("978-0132350884")).isTrue();
    }

    @Test
    @DisplayName("existsByIsbn should return false when ISBN not found")
    void existsByIsbn_shouldReturnFalse() {
        assertThat(bookRepository.existsByIsbn("000-0000000000")).isFalse();
    }

    @Test
    @DisplayName("existsByIsbnAndIdNot should return false for same book")
    void existsByIsbnAndIdNot_shouldReturnFalse_forSameBook() {
        assertThat(bookRepository.existsByIsbnAndIdNot("978-0132350884", savedBook.getId())).isFalse();
    }

    @Test
    @DisplayName("existsByIsbnAndIdNot should return true for different book with same ISBN")
    void existsByIsbnAndIdNot_shouldReturnTrue_forDifferentBook() {
        assertThat(bookRepository.existsByIsbnAndIdNot("978-0132350884", 999L)).isTrue();
    }

    @Test
    @DisplayName("softDeleteById should mark book as deleted")
    void softDeleteById_shouldMarkDeleted() {
        bookRepository.softDeleteById(savedBook.getId());

        // findById uses @SQLRestriction so deleted book won't be returned
        Optional<Book> result = bookRepository.findById(savedBook.getId());
        assertThat(result).isEmpty();

        // findByIdIncludingDeleted bypasses the restriction
        Optional<Book> deletedBook = bookRepository.findByIdIncludingDeleted(savedBook.getId());
        assertThat(deletedBook).isPresent();
        assertThat(deletedBook.get().isDeleted()).isTrue();
    }

    @Test
    @DisplayName("findAll should not return soft-deleted books")
    void findAll_shouldExcludeDeletedBooks() {
        bookRepository.softDeleteById(savedBook.getId());

        assertThat(bookRepository.findAll()).isEmpty();
    }
}
