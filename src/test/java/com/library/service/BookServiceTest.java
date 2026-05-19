package com.library.service;

import com.library.dto.BookRequest;
import com.library.dto.BookResponse;
import com.library.entity.Book;
import com.library.entity.Book.BookCategory;
import com.library.exception.BusinessException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.BookMapper;
import com.library.repository.BookRepository;
import com.library.service.impl.BookServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BookService Unit Tests")
class BookServiceTest {

    @Mock BookRepository bookRepository;
    @Mock BookMapper     bookMapper;

    @InjectMocks BookServiceImpl bookService;

    private Book         sampleBook;
    private BookRequest  sampleRequest;
    private BookResponse sampleResponse;

    @BeforeEach
    void setUp() {
        sampleBook = Book.builder()
                .id(1L).title("Clean Code").author("Robert C. Martin")
                .isbn("978-0132350884").totalCopies(5).availableCopies(5)
                .category(BookCategory.TECHNOLOGY).deleted(false)
                .build();

        sampleRequest = BookRequest.builder()
                .title("Clean Code").author("Robert C. Martin")
                .isbn("978-0132350884").totalCopies(5).availableCopies(5)
                .category(BookCategory.TECHNOLOGY)
                .build();

        sampleResponse = BookResponse.builder()
                .id(1L).title("Clean Code").author("Robert C. Martin")
                .isbn("978-0132350884").totalCopies(5).availableCopies(5)
                .build();
    }

    @Nested
    @DisplayName("createBook")
    class CreateBook {

        @Test
        @DisplayName("should create book when ISBN is unique")
        void shouldCreateBook_whenIsbnIsUnique() {
            when(bookRepository.existsByIsbn(sampleRequest.getIsbn())).thenReturn(false);
            when(bookMapper.toEntity(sampleRequest)).thenReturn(sampleBook);
            when(bookRepository.save(sampleBook)).thenReturn(sampleBook);
            when(bookMapper.toResponse(sampleBook)).thenReturn(sampleResponse);

            BookResponse result = bookService.createBook(sampleRequest);

            assertThat(result).isNotNull();
            assertThat(result.getIsbn()).isEqualTo("978-0132350884");
            verify(bookRepository).save(sampleBook);
        }

        @Test
        @DisplayName("should throw BusinessException when ISBN already exists")
        void shouldThrow_whenIsbnAlreadyExists() {
            when(bookRepository.existsByIsbn(sampleRequest.getIsbn())).thenReturn(true);

            assertThatThrownBy(() -> bookService.createBook(sampleRequest))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("978-0132350884");

            verify(bookRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("getBookById")
    class GetBookById {

        @Test
        @DisplayName("should return book when found")
        void shouldReturnBook_whenFound() {
            when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
            when(bookMapper.toResponse(sampleBook)).thenReturn(sampleResponse);

            BookResponse result = bookService.getBookById(1L);

            assertThat(result.getId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when not found")
        void shouldThrow_whenNotFound() {
            when(bookRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> bookService.getBookById(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }

    @Test
    @DisplayName("getAllBooks should return paginated results")
    void shouldReturnPaginatedBooks() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("title"));
        Page<Book> bookPage = new PageImpl<>(List.of(sampleBook), pageable, 1);

        when(bookRepository.findAll(pageable)).thenReturn(bookPage);
        when(bookMapper.toResponse(sampleBook)).thenReturn(sampleResponse);

        Page<BookResponse> result = bookService.getAllBooks(pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
    }

    @Nested
    @DisplayName("updateBook")
    class UpdateBook {

        @Test
        @DisplayName("should update book successfully")
        void shouldUpdateBook() {
            when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
            when(bookRepository.existsByIsbnAndIdNot(sampleRequest.getIsbn(), 1L)).thenReturn(false);
            when(bookRepository.save(sampleBook)).thenReturn(sampleBook);
            when(bookMapper.toResponse(sampleBook)).thenReturn(sampleResponse);

            BookResponse result = bookService.updateBook(1L, sampleRequest);

            assertThat(result).isNotNull();
            verify(bookMapper).updateEntity(sampleRequest, sampleBook);
        }

        @Test
        @DisplayName("should throw when ISBN belongs to another book")
        void shouldThrow_whenIsbnConflict() {
            when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
            when(bookRepository.existsByIsbnAndIdNot(sampleRequest.getIsbn(), 1L)).thenReturn(true);

            assertThatThrownBy(() -> bookService.updateBook(1L, sampleRequest))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("already used");
        }

        @Test
        @DisplayName("should throw when availableCopies exceeds totalCopies minus borrowed")
        void shouldThrow_whenAvailableExceedsBorrowedConstraint() {
            // 2 copies currently borrowed (total=5, available=3)
            sampleBook.setTotalCopies(5);
            sampleBook.setAvailableCopies(3);

            // Request tries to set available=5 with total=5, but 2 are borrowed
            BookRequest badRequest = BookRequest.builder()
                    .title("Clean Code").author("Robert C. Martin")
                    .isbn("978-0132350884").totalCopies(5).availableCopies(5)
                    .build();

            when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
            when(bookRepository.existsByIsbnAndIdNot(anyString(), anyLong())).thenReturn(false);

            assertThatThrownBy(() -> bookService.updateBook(1L, badRequest))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("borrowed copies");
        }
    }

    @Nested
    @DisplayName("deleteBook")
    class DeleteBook {

        @Test
        @DisplayName("should soft-delete book when no active borrows")
        void shouldSoftDelete_whenNoActiveBorrows() {
            when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));

            bookService.deleteBook(1L);

            verify(bookRepository).softDeleteById(1L);
        }

        @Test
        @DisplayName("should throw when book not found")
        void shouldThrow_whenBookNotFound() {
            when(bookRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> bookService.deleteBook(99L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}
