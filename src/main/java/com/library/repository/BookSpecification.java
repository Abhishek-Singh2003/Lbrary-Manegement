package com.library.repository;

import com.library.dto.BookSearchRequest;
import com.library.entity.Book;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class BookSpecification {

    private BookSpecification() {}

    public static Specification<Book> withFilters(BookSearchRequest search) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(search.getTitle())) {
                predicates.add(cb.like(cb.lower(root.get("title")),
                        "%" + search.getTitle().toLowerCase() + "%"));
            }
            if (StringUtils.hasText(search.getAuthor())) {
                predicates.add(cb.like(cb.lower(root.get("author")),
                        "%" + search.getAuthor().toLowerCase() + "%"));
            }
            if (StringUtils.hasText(search.getIsbn())) {
                predicates.add(cb.equal(root.get("isbn"), search.getIsbn().trim()));
            }
            if (search.getCategory() != null) {
                predicates.add(cb.equal(root.get("category"), search.getCategory()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
