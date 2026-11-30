package com.banking.app.customExceptions;

// Thrown when a SQlException occurs at the DAO layer
public class DataAccessException extends RuntimeException {
    public DataAccessException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
