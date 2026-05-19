package com.library.service;

import com.library.dto.BookRequest;
import com.library.dto.BookResponse;
import com.library.dto.BookSearchRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BookService {

    BookResponse createBook(BookRequest request);

    BookResponse getBookById(Long id);

    Page<BookResponse> getAllBooks(Pageable pageable);

    Page<BookResponse> searchBooks(BookSearchRequest search, Pageable pageable);

    BookResponse updateBook(Long id, BookRequest request);

    void deleteBook(Long id);
}
