package com.banking.app.customExceptions;

// Thrown when a logged in customer tries to modify another bank account
// that doesn't belong to them
public class RestrictedAccessException extends RuntimeException {
    public RestrictedAccessException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
