package com.library.service;

import com.library.dto.IssueRequest;
import com.library.dto.TransactionResponse;
import com.library.entity.Book;
import com.library.entity.Book.BookCategory;
import com.library.entity.Member;
import com.library.entity.Member.MemberStatus;
import com.library.entity.Transaction;
import com.library.entity.Transaction.TransactionStatus;
import com.library.exception.BookNotAvailableException;
import com.library.exception.DuplicateTransactionException;
import com.library.exception.InvalidTransactionStateException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.TransactionMapper;
import com.library.repository.BookRepository;
import com.library.repository.MemberRepository;
import com.library.repository.TransactionRepository;
import com.library.service.impl.TransactionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TransactionService Unit Tests")
class TransactionServiceTest {

    @Mock TransactionRepository transactionRepository;
    @Mock BookRepository        bookRepository;
    @Mock MemberRepository      memberRepository;
    @Mock TransactionMapper     transactionMapper;

    @InjectMocks TransactionServiceImpl transactionService;

    private Book        book;
    private Member      member;
    private Transaction transaction;
    private TransactionResponse txnResponse;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(transactionService, "loanPeriodDays", 14);

        book = Book.builder()
                .id(1L).title("Clean Code").isbn("978-0132350884")
                .totalCopies(5).availableCopies(3)
                .category(BookCategory.TECHNOLOGY).deleted(false)
                .build();

        member = Member.builder()
                .id(1L).name("Alice Johnson")
                .email("alice@example.com").phone("+1234567890")
                .status(MemberStatus.ACTIVE)
                .build();

        transaction = Transaction.builder()
                .id(1L).book(book).member(member)
                .issuedAt(LocalDateTime.now())
                .dueDate(LocalDateTime.now().plusDays(14))
                .status(TransactionStatus.ISSUED)
                .build();

        txnResponse = TransactionResponse.builder()
                .id(1L).bookId(1L).bookTitle("Clean Code")
                .memberId(1L).memberName("Alice Johnson")
                .status(TransactionStatus.ISSUED)
                .build();
    }

    @Nested
    @DisplayName("issueBook")
    class IssueBook {

        @Test
        @DisplayName("should issue book when all conditions are met")
        void shouldIssueBook_whenValid() {
            when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
            when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
            when(transactionRepository.existsByBookIdAndMemberIdAndStatus(1L, 1L, TransactionStatus.ISSUED))
                    .thenReturn(false);
            when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
            when(transactionMapper.toResponse(transaction)).thenReturn(txnResponse);

            TransactionResponse result = transactionService.issueBook(new IssueRequest(1L, 1L));

            assertThat(result.getStatus()).isEqualTo(TransactionStatus.ISSUED);
            assertThat(book.getAvailableCopies()).isEqualTo(2); // decremented from 3
            verify(bookRepository).save(book);
        }

        @Test
        @DisplayName("should throw BookNotAvailableException when no copies available")
        void shouldThrow_whenNoCopiesAvailable() {
            book.setAvailableCopies(0);
            when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
            when(memberRepository.findById(1L)).thenReturn(Optional.of(member));

            assertThatThrownBy(() -> transactionService.issueBook(new IssueRequest(1L, 1L)))
                    .isInstanceOf(BookNotAvailableException.class)
                    .hasMessageContaining("Clean Code");
        }

        @Test
        @DisplayName("should throw InvalidTransactionStateException when member is not active")
        void shouldThrow_whenMemberNotActive() {
            member.setStatus(MemberStatus.INACTIVE);
            when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
            when(memberRepository.findById(1L)).thenReturn(Optional.of(member));

            assertThatThrownBy(() -> transactionService.issueBook(new IssueRequest(1L, 1L)))
                    .isInstanceOf(InvalidTransactionStateException.class)
                    .hasMessageContaining("INACTIVE");
        }

        @Test
        @DisplayName("should throw DuplicateTransactionException when already issued")
        void shouldThrow_whenAlreadyIssued() {
            when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
            when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
            when(transactionRepository.existsByBookIdAndMemberIdAndStatus(1L, 1L, TransactionStatus.ISSUED))
                    .thenReturn(true);

            assertThatThrownBy(() -> transactionService.issueBook(new IssueRequest(1L, 1L)))
                    .isInstanceOf(DuplicateTransactionException.class);
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when book not found")
        void shouldThrow_whenBookNotFound() {
            when(bookRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> transactionService.issueBook(new IssueRequest(99L, 1L)))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }

    @Nested
    @DisplayName("returnBook")
    class ReturnBook {

        @Test
        @DisplayName("should return book and increment availableCopies")
        void shouldReturnBook_andIncrementCopies() {
            when(transactionRepository.findById(1L)).thenReturn(Optional.of(transaction));
            when(transactionRepository.save(transaction)).thenReturn(transaction);
            when(transactionMapper.toResponse(transaction)).thenReturn(txnResponse);

            transactionService.returnBook(1L);

            assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.RETURNED);
            assertThat(transaction.getReturnedAt()).isNotNull();
            assertThat(book.getAvailableCopies()).isEqualTo(4); // incremented from 3
            verify(bookRepository).save(book);
        }

        @Test
        @DisplayName("should throw InvalidTransactionStateException when already returned")
        void shouldThrow_whenAlreadyReturned() {
            transaction.setStatus(TransactionStatus.RETURNED);
            when(transactionRepository.findById(1L)).thenReturn(Optional.of(transaction));

            assertThatThrownBy(() -> transactionService.returnBook(1L))
                    .isInstanceOf(InvalidTransactionStateException.class)
                    .hasMessageContaining("RETURNED");
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when transaction not found")
        void shouldThrow_whenTransactionNotFound() {
            when(transactionRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> transactionService.returnBook(99L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Test
    @DisplayName("markOverdue should call repository bulk update and return count")
    void shouldMarkOverdue_andReturnCount() {
        when(transactionRepository.markOverdueTransactions(any(LocalDateTime.class))).thenReturn(3);

        int count = transactionService.markOverdue();

        assertThat(count).isEqualTo(3);
        verify(transactionRepository).markOverdueTransactions(any(LocalDateTime.class));
    }
}
