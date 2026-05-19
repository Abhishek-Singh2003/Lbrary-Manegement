package com.library.repository;

import com.library.entity.Book;
import com.library.entity.Book.BookCategory;
import com.library.entity.Member;
import com.library.entity.Member.MemberStatus;
import com.library.entity.Transaction;
import com.library.entity.Transaction.TransactionStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("TransactionRepository Tests")
class TransactionRepositoryTest {

    @Autowired TransactionRepository transactionRepository;
    @Autowired BookRepository        bookRepository;
    @Autowired MemberRepository      memberRepository;

    private Book   book;
    private Member member;

    @BeforeEach
    void setUp() {
        book = bookRepository.save(Book.builder()
                .title("Clean Code").author("Robert C. Martin")
                .isbn("978-0132350884").totalCopies(5).availableCopies(4)
                .category(BookCategory.TECHNOLOGY).deleted(false)
                .build());

        member = memberRepository.save(Member.builder()
                .name("Alice Johnson").email("alice@example.com")
                .phone("+1234567890").status(MemberStatus.ACTIVE)
                .build());
    }

    private Transaction saveTransaction(TransactionStatus status, LocalDateTime dueDate) {
        return transactionRepository.save(Transaction.builder()
                .book(book).member(member)
                .issuedAt(LocalDateTime.now().minusDays(1))
                .dueDate(dueDate)
                .status(status)
                .build());
    }

    @Test
    @DisplayName("findByMemberId should return transactions for member")
    void findByMemberId_shouldReturnTransactions() {
        saveTransaction(TransactionStatus.ISSUED, LocalDateTime.now().plusDays(13));

        Page<Transaction> result = transactionRepository.findByMemberId(
                member.getId(), PageRequest.of(0, 10));

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getMember().getId()).isEqualTo(member.getId());
    }

    @Test
    @DisplayName("findByBookId should return transactions for book")
    void findByBookId_shouldReturnTransactions() {
        saveTransaction(TransactionStatus.ISSUED, LocalDateTime.now().plusDays(13));

        Page<Transaction> result = transactionRepository.findByBookId(
                book.getId(), PageRequest.of(0, 10));

        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("existsByBookIdAndMemberIdAndStatus should return true when active issue exists")
    void existsByBookIdAndMemberIdAndStatus_shouldReturnTrue() {
        saveTransaction(TransactionStatus.ISSUED, LocalDateTime.now().plusDays(13));

        boolean exists = transactionRepository.existsByBookIdAndMemberIdAndStatus(
                book.getId(), member.getId(), TransactionStatus.ISSUED);

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("existsByBookIdAndMemberIdAndStatus should return false after return")
    void existsByBookIdAndMemberIdAndStatus_shouldReturnFalse_afterReturn() {
        saveTransaction(TransactionStatus.RETURNED, LocalDateTime.now().plusDays(13));

        boolean exists = transactionRepository.existsByBookIdAndMemberIdAndStatus(
                book.getId(), member.getId(), TransactionStatus.ISSUED);

        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("markOverdueTransactions should update past-due ISSUED records")
    void markOverdueTransactions_shouldUpdatePastDueRecords() {
        // One overdue (due yesterday), one not overdue (due tomorrow)
        saveTransaction(TransactionStatus.ISSUED, LocalDateTime.now().minusDays(1));
        saveTransaction(TransactionStatus.ISSUED, LocalDateTime.now().plusDays(1));

        int count = transactionRepository.markOverdueTransactions(LocalDateTime.now());

        assertThat(count).isEqualTo(1);

        Page<Transaction> overdue = transactionRepository.findByStatus(
                TransactionStatus.OVERDUE, PageRequest.of(0, 10));
        assertThat(overdue.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("findByStatus should return only matching status records")
    void findByStatus_shouldReturnMatchingRecords() {
        saveTransaction(TransactionStatus.ISSUED, LocalDateTime.now().plusDays(13));
        saveTransaction(TransactionStatus.RETURNED, LocalDateTime.now().plusDays(13));

        Page<Transaction> issued = transactionRepository.findByStatus(
                TransactionStatus.ISSUED, PageRequest.of(0, 10));

        assertThat(issued.getTotalElements()).isEqualTo(1);
        assertThat(issued.getContent().get(0).getStatus()).isEqualTo(TransactionStatus.ISSUED);
    }
}
