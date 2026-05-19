package com.library.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.dto.BookRequest;
import com.library.dto.BookResponse;
import com.library.entity.Book.BookCategory;
import com.library.exception.BusinessException;
import com.library.exception.GlobalExceptionHandler;
import com.library.exception.ResourceNotFoundException;
import com.library.service.BookService;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("BookController Tests")
class BookControllerTest {

    @Autowired MockMvc       mockMvc;
    @Autowired ObjectMapper  objectMapper;
    @MockBean  BookService   bookService;

    private BookRequest  validRequest;
    private BookResponse sampleResponse;

    @BeforeEach
    void setUp() {
        validRequest = BookRequest.builder()
                .title("Clean Code").author("Robert C. Martin")
                .isbn("978-0132350884").totalCopies(5).availableCopies(5)
                .category(BookCategory.TECHNOLOGY)
                .build();

        sampleResponse = BookResponse.builder()
                .id(1L).title("Clean Code").author("Robert C. Martin")
                .isbn("978-0132350884").totalCopies(5).availableCopies(5)
                .category(BookCategory.TECHNOLOGY)
                .build();
    }

    @Test
    @DisplayName("POST /books - should return 201 when book is created")
    void createBook_shouldReturn201() throws Exception {
        when(bookService.createBook(any(BookRequest.class))).thenReturn(sampleResponse);

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.isbn").value("978-0132350884"));
    }

    @Test
    @DisplayName("POST /books - should return 400 when title is blank")
    void createBook_shouldReturn400_whenTitleBlank() throws Exception {
        validRequest.setTitle("");

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("POST /books - should return 400 when ISBN is duplicate")
    void createBook_shouldReturn400_whenDuplicateIsbn() throws Exception {
        when(bookService.createBook(any())).thenThrow(new BusinessException("ISBN already exists"));

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("ISBN already exists"));
    }

    @Test
    @DisplayName("GET /books/{id} - should return 200 when book found")
    void getBook_shouldReturn200() throws Exception {
        when(bookService.getBookById(1L)).thenReturn(sampleResponse);

        mockMvc.perform(get("/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    @DisplayName("GET /books/{id} - should return 404 when book not found")
    void getBook_shouldReturn404() throws Exception {
        when(bookService.getBookById(99L)).thenThrow(new ResourceNotFoundException("Book", 99L));

        mockMvc.perform(get("/books/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("GET /books - should return paginated list")
    void getAllBooks_shouldReturnPage() throws Exception {
        Page<BookResponse> page = new PageImpl<>(List.of(sampleResponse),
                PageRequest.of(0, 10), 1);
        when(bookService.getAllBooks(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/books?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    @DisplayName("PUT /books/{id} - should return 200 when updated")
    void updateBook_shouldReturn200() throws Exception {
        when(bookService.updateBook(eq(1L), any(BookRequest.class))).thenReturn(sampleResponse);

        mockMvc.perform(put("/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    @DisplayName("DELETE /books/{id} - should return 200 when deleted")
    void deleteBook_shouldReturn200() throws Exception {
        doNothing().when(bookService).deleteBook(1L);

        mockMvc.perform(delete("/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
