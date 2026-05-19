package com.library.dto;

import com.library.entity.Book.BookCategory;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookResponse {

    private Long id;
    private String title;
    private String author;
    private String isbn;
    private BookCategory category;
    private Integer totalCopies;
    private Integer availableCopies;
    private String shelfLocation;
    private boolean deleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
