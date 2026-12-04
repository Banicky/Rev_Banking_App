package com.banking.app.customExceptions;

// Thrown when email already exists in database
public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String email) {
        String msg = String.format("An account with the email '%s' already exists", email);
        super(msg);
    }
}
