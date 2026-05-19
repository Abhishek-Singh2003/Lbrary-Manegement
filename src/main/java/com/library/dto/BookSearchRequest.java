package com.library.dto;

import com.library.entity.Book.BookCategory;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookSearchRequest {

    private String title;
    private String author;
    private String isbn;
    private BookCategory category;
}
