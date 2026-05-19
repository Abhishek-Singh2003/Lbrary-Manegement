package com.library.validation;

import com.library.dto.BookRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class BookCopiesValidator implements ConstraintValidator<ValidBookCopies, BookRequest> {

    @Override
    public boolean isValid(BookRequest request, ConstraintValidatorContext context) {
        if (request.getTotalCopies() == null || request.getAvailableCopies() == null) {
            return true; // handled by @NotNull on individual fields
        }
        return request.getAvailableCopies() <= request.getTotalCopies();
    }
}
