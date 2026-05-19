package com.library.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = BookCopiesValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidBookCopies {

    String message() default "Available copies cannot exceed total copies";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
