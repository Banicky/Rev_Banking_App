package com.banking.app.dataAccess;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.banking.app.models.AccountStatus;
import com.banking.app.models.BankAccount;
import java.sql.Connection;

public interface BankAccountDAO {
    
    BankAccount createAccount(BankAccount account);

    Optional<BankAccount> getAccountByNumber(long accountNumber);

    List<BankAccount> getAccountsByCustomerId(UUID customerId);

    int close(long accountNumber, AccountStatus newStatus);

    // // US-10 to US-15: balance change inside a JDBC transaction
    int updateBalance(Connection conn, UUID accountId, BigDecimal newBalance);
    
}
