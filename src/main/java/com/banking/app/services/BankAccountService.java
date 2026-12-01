package com.banking.app.services;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

import com.banking.app.config.PostgresConnection;
import com.banking.app.customExceptions.DataAccessException;
import com.banking.app.customExceptions.InsufficientFundsException;
import com.banking.app.customExceptions.RestrictedAccessException;
import com.banking.app.dataAccess.BankAccountDAO;
import com.banking.app.dataAccess.TransactionDAO;
import com.banking.app.models.AccountStatus;
import com.banking.app.models.AccountType;
import com.banking.app.models.BankAccount;
import com.banking.app.models.Customer;
import com.banking.app.models.Transaction;
import com.banking.app.models.TransactionType;

import java.util.List;
import java.util.Optional;

import com.banking.app.customExceptions.AccountNotActiveException;
import com.banking.app.customExceptions.AccountNotFoundException;

public class BankAccountService {

    private BankAccountDAO accountDao;
    private TransactionDAO transactionDao;

    public BankAccountService(BankAccountDAO accountDao, TransactionDAO transactionDao) {
        this.accountDao = accountDao;
        this.transactionDao = transactionDao;
    }

    // Currently, anyone can open as many accounts as they like???
    public BankAccount openAccount(Customer customer, AccountType accType) {
        BankAccount bankAcc = new BankAccount();
        bankAcc.setCustomerId(customer.getCustomerId());
        bankAcc.setAccountType(accType);
        bankAcc.setBalance(BigDecimal.valueOf(0));
        bankAcc = accountDao.createAccount(bankAcc);
        return bankAcc;
    }

    
    public List<BankAccount> getAllAccounts(Customer customer) {
        List<BankAccount> accountList = accountDao.getAccountsByCustomerId(customer.getCustomerId());
        return accountList;
    }


    // Change later to have similar exception handling as deposit()!!!
    public int closeAccount(long userInputInt, Customer customer) {
        // check if customer owns that account
        Optional<BankAccount> account = accountDao.getAccountByNumber(userInputInt);
        if (account.isPresent()) {
            if (account.get().getCustomerId().equals(customer.getCustomerId())) {

                // Ensure account doesn't have money in it or is already closed
                // before actually closing it
                if (account.get().getAccountStatus() != AccountStatus.ACTIVE
                    || account.get().getBalance().compareTo(BigDecimal.valueOf(0)) > 0)
                {
                    return 0;
                }

                int result = accountDao.close(userInputInt, AccountStatus.CLOSED);
                return result;
            } else {
                throw new RestrictedAccessException("You can only update your own accounts!", null);
            }

        } else {
            return 0;
        }
    }


    // Helper method for verifying account ownership and account status
    private BankAccount getActiveAccount(Customer customer, long accountNumber) {
        Optional<BankAccount> account = accountDao.getAccountByNumber(accountNumber);
        if (account.isEmpty()) {
            throw new AccountNotFoundException("Account with that number doesn't exist", null);
        }
        BankAccount acc = account.get();

        if (!acc.getCustomerId().equals(customer.getCustomerId())) {
            throw new RestrictedAccessException("You do not own this account", null);
        }

        if (acc.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new AccountNotActiveException("Account is not active");
        }

        return acc;
    }

    // Helper method to ensure user provided a valid input for the amount field
    private void validateAmount(BigDecimal amount) {
        if (amount.compareTo(new BigDecimal(0)) <= 0) {
            throw new IllegalArgumentException("Amount can't be 0 or negative");
        }

        if (amount.scale() > 2) {
            throw new IllegalArgumentException("Amount can't have more than 2 decimals places");
        }
    }


    public BigDecimal deposit(Customer customer, long accountNumber, BigDecimal amount) {
        BankAccount acc = getActiveAccount(customer, accountNumber);
        validateAmount(amount);

        try (Connection conn = PostgresConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                BigDecimal newBalance = acc.getBalance().add(amount);
                
                Transaction t = new Transaction();
                t.setTransactionType(TransactionType.DEPOSIT.name());
                t.setAmount(amount);
                t.setDestAccountId(acc.getAccountId());
                t.setDestBalanceAfter(newBalance);
                t.setInitiatedByCustomerId(customer.getCustomerId());

                Transaction transactionResult = transactionDao.insert(conn, t);
                int balanceUpdateResult = accountDao.updateBalance(conn, acc.getAccountId(), newBalance);
                if (balanceUpdateResult != 1) {
                    throw new DataAccessException("No rows were updated", null);
                }

                conn.commit();
                return newBalance;

            } catch (RuntimeException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new DataAccessException("Deposit failed", e);
        }
    }


    public BigDecimal withdraw(Customer customer, long accountNumber, BigDecimal amount) {
        BankAccount acc = getActiveAccount(customer, accountNumber);
        validateAmount(amount);

        // Amount requested to withdraw exceeds available balance
        if (amount.compareTo(acc.getBalance()) > 0) {
            throw new InsufficientFundsException("You cannot withdraw more than what you have in balance");
        }

        try (Connection conn = PostgresConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                BigDecimal newBalance = acc.getBalance().subtract(amount);
                
                Transaction t = new Transaction();
                t.setTransactionType(TransactionType.WITHDRAWAL.name());
                t.setAmount(amount);
                t.setSrcAccountId(acc.getAccountId());
                t.setSrcBalanceAfter(newBalance);
                t.setInitiatedByCustomerId(customer.getCustomerId());

                Transaction transactionResult = transactionDao.insert(conn, t);
                int balanceUpdateResult = accountDao.updateBalance(conn, acc.getAccountId(), newBalance);
                if (balanceUpdateResult != 1) {
                    throw new DataAccessException("No rows were updated", null);
                }

                conn.commit();
                return newBalance;

            } catch (RuntimeException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new DataAccessException("Withdrawal failed", e);
        }

    }
}
