package com.library.service;

import com.library.dto.IssueRequest;
import com.library.dto.TransactionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TransactionService {

    TransactionResponse issueBook(IssueRequest request);

    TransactionResponse returnBook(Long transactionId);

    TransactionResponse getById(Long transactionId);

    Page<TransactionResponse> getAll(Pageable pageable);

    Page<TransactionResponse> getByMember(Long memberId, Pageable pageable);

    Page<TransactionResponse> getByBook(Long bookId, Pageable pageable);

    Page<TransactionResponse> getOverdue(Pageable pageable);

    int markOverdue();
}
