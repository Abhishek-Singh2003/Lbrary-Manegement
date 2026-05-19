package com.library.dto;

import com.library.entity.Book.BookCategory;
import com.library.validation.ValidBookCopies;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ValidBookCopies
public class BookRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;

    @NotBlank(message = "Author is required")
    @Size(max = 255, message = "Author must not exceed 255 characters")
    private String author;

    @NotBlank(message = "ISBN is required")
    @Pattern(regexp = "^[0-9\\-]{10,20}$", message = "ISBN must be 10–20 digits/hyphens")
    private String isbn;

    private BookCategory category;

    @NotNull(message = "Total copies is required")
    @Min(value = 0, message = "Total copies must be >= 0")
    private Integer totalCopies;

    @NotNull(message = "Available copies is required")
    @Min(value = 0, message = "Available copies must be >= 0")
    private Integer availableCopies;

    @Size(max = 50, message = "Shelf location must not exceed 50 characters")
    private String shelfLocation;
}
