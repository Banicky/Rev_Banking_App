package com.banking.app.dataAccess;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.banking.app.models.AccountStatus;
import com.banking.app.models.BankAccount;
import com.banking.app.models.Transaction;

public interface BankAccountDAO {
    
    BankAccount createAccount(BankAccount account);

    Optional<BankAccount> getAccountByNumber(long accountNumber);

    List<BankAccount> getAccountsByCustomerId(UUID customerId);

    int close(long accountNumber, AccountStatus newStatus);

    Transaction deposit(Transaction t);

    Transaction withdraw(Transaction t);
    
    void transfer(Transaction t);

    Transaction wireTransfer(Transaction t);

    int updateStatus(long accountNumber, AccountStatus newStatus, UUID employeeId);
}
