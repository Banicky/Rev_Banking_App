package com.banking.app.customExceptions;

public class AccountNotActiveException extends RuntimeException {
    public AccountNotActiveException(String msg) {
        super(msg);
    }
}
