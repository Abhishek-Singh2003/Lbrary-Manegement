package com.library.service.impl;

import com.library.dto.BookRequest;
import com.library.dto.BookResponse;
import com.library.dto.BookSearchRequest;
import com.library.entity.Book;
import com.library.entity.Transaction.TransactionStatus;
import com.library.exception.BusinessException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.BookMapper;
import com.library.repository.BookRepository;
import com.library.repository.BookSpecification;
import com.library.service.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

    @Override
    @Transactional
    public BookResponse createBook(BookRequest request) {
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BusinessException("Book with ISBN '" + request.getIsbn() + "' already exists");
        }
        Book saved = bookRepository.save(bookMapper.toEntity(request));
        log.info("Book created: id={}, isbn={}", saved.getId(), saved.getIsbn());
        return bookMapper.toResponse(saved);
    }

    @Override
    public BookResponse getBookById(Long id) {
        return bookMapper.toResponse(findActiveBookById(id));
    }

    @Override
    public Page<BookResponse> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable).map(bookMapper::toResponse);
    }

    @Override
    public Page<BookResponse> searchBooks(BookSearchRequest search, Pageable pageable) {
        return bookRepository.findAll(BookSpecification.withFilters(search), pageable)
                .map(bookMapper::toResponse);
    }

    @Override
    @Transactional
    public BookResponse updateBook(Long id, BookRequest request) {
        Book book = findActiveBookById(id);

        if (bookRepository.existsByIsbnAndIdNot(request.getIsbn(), id)) {
            throw new BusinessException("ISBN '" + request.getIsbn() + "' is already used by another book");
        }

        int borrowedCopies = book.getTotalCopies() - book.getAvailableCopies();
        if (request.getAvailableCopies() > request.getTotalCopies() - borrowedCopies) {
            throw new BusinessException(
                    "Available copies cannot exceed total copies minus currently borrowed copies (" + borrowedCopies + ")");
        }

        bookMapper.updateEntity(request, book);
        Book saved = bookRepository.save(book);
        log.info("Book updated: id={}", saved.getId());
        return bookMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteBook(Long id) {
        Book book = findActiveBookById(id);

        long activeBorrows = book.getTransactions().stream()
                .filter(t -> t.getStatus() == TransactionStatus.ISSUED)
                .count();
        if (activeBorrows > 0) {
            throw new BusinessException("Cannot delete book with " + activeBorrows + " active borrow(s)");
        }

        bookRepository.softDeleteById(id);
        log.info("Book soft-deleted: id={}", id);
    }

    private Book findActiveBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", id));
    }
}
