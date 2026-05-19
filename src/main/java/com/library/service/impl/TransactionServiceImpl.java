package com.library.service.impl;

import com.library.dto.IssueRequest;
import com.library.dto.TransactionResponse;
import com.library.entity.Book;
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
import com.library.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TransactionServiceImpl implements TransactionService {

    @Value("${library.transaction.loan-period-days:14}")
    private int loanPeriodDays;

    private final TransactionRepository transactionRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final TransactionMapper transactionMapper;

    // ── Issue ─────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public TransactionResponse issueBook(IssueRequest request) {
        Book book = findBook(request.getBookId());
        Member member = findMember(request.getMemberId());

        validateMemberActive(member);
        validateBookAvailable(book);
        validateNoDuplicateIssue(book, member);

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        LocalDateTime now = LocalDateTime.now();
        Transaction transaction = Transaction.builder()
                .book(book)
                .member(member)
                .issuedAt(now)
                .dueDate(now.plusDays(loanPeriodDays))
                .status(TransactionStatus.ISSUED)
                .build();

        Transaction saved = transactionRepository.save(transaction);
        log.info("Book '{}' issued to member '{}', transaction id={}", book.getTitle(), member.getName(), saved.getId());
        return transactionMapper.toResponse(saved);
    }

    // ── Return ────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public TransactionResponse returnBook(Long transactionId) {
        Transaction transaction = findTransaction(transactionId);

        if (transaction.getStatus() == TransactionStatus.RETURNED) {
            throw new InvalidTransactionStateException(
                    "Transaction " + transactionId + " is already in RETURNED state");
        }

        LocalDateTime now = LocalDateTime.now();
        transaction.setReturnedAt(now);
        transaction.setStatus(TransactionStatus.RETURNED);

        Book book = transaction.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        Transaction saved = transactionRepository.save(transaction);
        log.info("Book '{}' returned by member '{}', transaction id={}",
                book.getTitle(), transaction.getMember().getName(), saved.getId());
        return transactionMapper.toResponse(saved);
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    @Override
    public TransactionResponse getById(Long transactionId) {
        return transactionMapper.toResponse(findTransaction(transactionId));
    }

    @Override
    public Page<TransactionResponse> getAll(Pageable pageable) {
        return transactionRepository.findAll(pageable).map(transactionMapper::toResponse);
    }

    @Override
    public Page<TransactionResponse> getByMember(Long memberId, Pageable pageable) {
        if (!memberRepository.existsById(memberId)) {
            throw new ResourceNotFoundException("Member", memberId);
        }
        return transactionRepository.findByMemberId(memberId, pageable).map(transactionMapper::toResponse);
    }

    @Override
    public Page<TransactionResponse> getByBook(Long bookId, Pageable pageable) {
        if (!bookRepository.existsById(bookId)) {
            throw new ResourceNotFoundException("Book", bookId);
        }
        return transactionRepository.findByBookId(bookId, pageable).map(transactionMapper::toResponse);
    }

    @Override
    public Page<TransactionResponse> getOverdue(Pageable pageable) {
        return transactionRepository.findByStatus(TransactionStatus.OVERDUE, pageable)
                .map(transactionMapper::toResponse);
    }

    @Override
    @Transactional
    public int markOverdue() {
        int count = transactionRepository.markOverdueTransactions(LocalDateTime.now());
        log.info("Marked {} transaction(s) as OVERDUE", count);
        return count;
    }

    // ── Validation helpers ────────────────────────────────────────────────────

    private void validateMemberActive(Member member) {
        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new InvalidTransactionStateException(
                    "Member '" + member.getName() + "' account is " + member.getStatus() +
                    ". Only ACTIVE members can borrow books");
        }
    }

    private void validateBookAvailable(Book book) {
        if (book.getAvailableCopies() <= 0) {
            throw new BookNotAvailableException(book.getTitle());
        }
    }

    private void validateNoDuplicateIssue(Book book, Member member) {
        boolean alreadyIssued = transactionRepository.existsByBookIdAndMemberIdAndStatus(
                book.getId(), member.getId(), TransactionStatus.ISSUED);
        if (alreadyIssued) {
            throw new DuplicateTransactionException(member.getName(), book.getTitle());
        }
    }

    // ── Finders ───────────────────────────────────────────────────────────────

    private Book findBook(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", id));
    }

    private Member findMember(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member", id));
    }

    private Transaction findTransaction(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", id));
    }
}
