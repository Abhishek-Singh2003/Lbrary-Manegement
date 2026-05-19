package com.library.repository;

import com.library.entity.Transaction;
import com.library.entity.Transaction.TransactionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Page<Transaction> findByMemberId(Long memberId, Pageable pageable);

    Page<Transaction> findByBookId(Long bookId, Pageable pageable);

    Page<Transaction> findByStatus(TransactionStatus status, Pageable pageable);

    boolean existsByBookIdAndMemberIdAndStatus(Long bookId, Long memberId, TransactionStatus status);

    Optional<Transaction> findByBookIdAndMemberIdAndStatus(Long bookId, Long memberId, TransactionStatus status);

    // Hibernate 6: use short enum name, not fully-qualified path
    @Modifying
    @Query("UPDATE Transaction t SET t.status = 'OVERDUE' WHERE t.status = 'ISSUED' AND t.dueDate < :now")
    int markOverdueTransactions(LocalDateTime now);
}
