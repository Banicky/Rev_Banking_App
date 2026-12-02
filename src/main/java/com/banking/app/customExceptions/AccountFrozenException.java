package com.banking.app.customExceptions;

// US-26: thrown instead of the generic AccountNotActiveException when status is FROZEN,
// so the presentation layer can show a "contact the bank" message
public class AccountFrozenException extends AccountNotActiveException {
    public AccountFrozenException(String msg) {
        super(msg);
    }
}
