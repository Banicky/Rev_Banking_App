package com.banking.app.customExceptions;

import com.banking.app.models.Transaction;

// Money moved but the Mongo note write failed
public class NoteSaveException extends RuntimeException {
    private final Transaction transaction;

    public NoteSaveException(String msg, Transaction transaction, Throwable cause) {
        super(msg, cause);
        this.transaction = transaction;
    }

    public Transaction getTransaction() {
        return transaction;
    }
}