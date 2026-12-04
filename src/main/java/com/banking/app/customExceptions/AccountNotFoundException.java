package com.banking.app.customExceptions;

public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
