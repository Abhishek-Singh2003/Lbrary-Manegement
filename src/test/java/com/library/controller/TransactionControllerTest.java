package com.library.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.dto.IssueRequest;
import com.library.dto.TransactionResponse;
import com.library.entity.Transaction.TransactionStatus;
import com.library.exception.BookNotAvailableException;
import com.library.exception.GlobalExceptionHandler;
import com.library.exception.InvalidTransactionStateException;
import com.library.exception.ResourceNotFoundException;
import com.library.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("TransactionController Tests")
class TransactionControllerTest {

    @Autowired MockMvc            mockMvc;
    @Autowired ObjectMapper       objectMapper;
    @MockBean  TransactionService transactionService;

    private TransactionResponse sampleResponse;

    @BeforeEach
    void setUp() {
        sampleResponse = TransactionResponse.builder()
                .id(1L).bookId(1L).bookTitle("Clean Code").bookIsbn("978-0132350884")
                .memberId(1L).memberName("Alice Johnson").memberEmail("alice@example.com")
                .issuedAt(LocalDateTime.now()).dueDate(LocalDateTime.now().plusDays(14))
                .status(TransactionStatus.ISSUED)
                .build();
    }

    @Test
    @DisplayName("POST /transactions/issue - should return 201 when issued")
    void issueBook_shouldReturn201() throws Exception {
        when(transactionService.issueBook(any(IssueRequest.class))).thenReturn(sampleResponse);

        mockMvc.perform(post("/transactions/issue")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new IssueRequest(1L, 1L))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("ISSUED"))
                .andExpect(jsonPath("$.data.bookTitle").value("Clean Code"));
    }

    @Test
    @DisplayName("POST /transactions/issue - should return 409 when no copies available")
    void issueBook_shouldReturn409_whenNotAvailable() throws Exception {
        when(transactionService.issueBook(any())).thenThrow(new BookNotAvailableException("Clean Code"));

        mockMvc.perform(post("/transactions/issue")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new IssueRequest(1L, 1L))))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("POST /transactions/issue - should return 400 when bookId is null")
    void issueBook_shouldReturn400_whenBookIdNull() throws Exception {
        mockMvc.perform(post("/transactions/issue")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bookId\": null, \"memberId\": 1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PATCH /transactions/{id}/return - should return 200 when returned")
    void returnBook_shouldReturn200() throws Exception {
        TransactionResponse returned = TransactionResponse.builder()
                .id(1L).status(TransactionStatus.RETURNED)
                .returnedAt(LocalDateTime.now()).build();
        when(transactionService.returnBook(1L)).thenReturn(returned);

        mockMvc.perform(patch("/transactions/1/return"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("RETURNED"));
    }

    @Test
    @DisplayName("PATCH /transactions/{id}/return - should return 400 when already returned")
    void returnBook_shouldReturn400_whenAlreadyReturned() throws Exception {
        when(transactionService.returnBook(1L))
                .thenThrow(new InvalidTransactionStateException("Transaction 1 is already in RETURNED state"));

        mockMvc.perform(patch("/transactions/1/return"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Transaction 1 is already in RETURNED state"));
    }

    @Test
    @DisplayName("GET /transactions/{id} - should return 200 when found")
    void getById_shouldReturn200() throws Exception {
        when(transactionService.getById(1L)).thenReturn(sampleResponse);

        mockMvc.perform(get("/transactions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    @DisplayName("GET /transactions/{id} - should return 404 when not found")
    void getById_shouldReturn404() throws Exception {
        when(transactionService.getById(99L)).thenThrow(new ResourceNotFoundException("Transaction", 99L));

        mockMvc.perform(get("/transactions/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /transactions - should return paginated list")
    void getAll_shouldReturnPage() throws Exception {
        Page<TransactionResponse> page = new PageImpl<>(List.of(sampleResponse),
                PageRequest.of(0, 10), 1);
        when(transactionService.getAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/transactions?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    @DisplayName("PATCH /transactions/mark-overdue - should return count")
    void markOverdue_shouldReturnCount() throws Exception {
        when(transactionService.markOverdue()).thenReturn(3);

        mockMvc.perform(patch("/transactions/mark-overdue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(3));
    }
}
