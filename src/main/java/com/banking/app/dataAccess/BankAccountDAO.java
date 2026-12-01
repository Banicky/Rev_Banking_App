package com.banking.app.dataAccess;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.banking.app.models.AccountStatus;
import com.banking.app.models.BankAccount;

public interface BankAccountDAO {
    
    BankAccount createAccount(BankAccount account);

    // US-08, ownership checks, transfers by internal id
    // Optional<BankAccount> getAccountById(UUID accountId);

    // // US-14: customer types a destination account number
    Optional<BankAccount> getAccountByNumber(long accountNumber);

    // // US-07, US-20: all accounts for one customer
    List<BankAccount> getAccountsByCustomerId(UUID customerId);

    int close(long accountNumber, AccountStatus newStatus);

    // // US-10 to US-15: balance change inside a JDBC transaction
    // boolean updateBalance(Connection conn, UUID accountId, BigDecimal newBalance);
}
