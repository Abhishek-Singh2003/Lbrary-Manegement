package com.library.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateTransactionException extends RuntimeException {

    public DuplicateTransactionException(String memberName, String bookTitle) {
        super("Member '" + memberName + "' has already issued book '" + bookTitle + "' and has not returned it yet");
    }
}
