package com.banking.app.services;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.banking.app.customExceptions.InsufficientFundsException;
import com.banking.app.customExceptions.RestrictedAccessException;
import com.banking.app.dataAccess.BankAccountDAO;
import com.banking.app.dataAccess.TransactionDAO;
import com.banking.app.models.AccountStatus;
import com.banking.app.models.AccountType;
import com.banking.app.models.BankAccount;
import com.banking.app.models.Customer;
import com.banking.app.models.Employee;
import com.banking.app.models.Transaction;
import com.banking.app.models.TransactionType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.banking.app.customExceptions.AccountFrozenException;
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
    private BankAccount getOwnedActiveAccount(Customer customer, long accountNumber) {
        Optional<BankAccount> account = accountDao.getAccountByNumber(accountNumber);
        if (account.isEmpty()) {
            throw new AccountNotFoundException("Account with that number doesn't exist", null);
        }
        BankAccount acc = account.get();

        if (!acc.getCustomerId().equals(customer.getCustomerId())) {
            throw new RestrictedAccessException("You do not own this account", null);
        }

        if (acc.getAccountStatus() == AccountStatus.CLOSED) {
            throw new AccountNotActiveException("Account is currently closed");
        }

        if (acc.getAccountStatus() == AccountStatus.FROZEN) {
            throw new AccountFrozenException("Account is currently frozen, please contact the bank.");
        }

        return acc;
    }

    private BankAccount getOwnedAccount(Customer customer, long accountNumber) {
        Optional<BankAccount> account = accountDao.getAccountByNumber(accountNumber);
        if (account.isEmpty()) {
            throw new AccountNotFoundException("Account with that number doesn't exist", null);
        }
        BankAccount acc = account.get();

        if (!acc.getCustomerId().equals(customer.getCustomerId())) {
            throw new RestrictedAccessException("You do not own this account", null);
        }

        return acc;
    }

    // Helper method just for verifying a single account is active
    private BankAccount getActiveAccount(long accountNumber) {
        Optional<BankAccount> account = accountDao.getAccountByNumber(accountNumber);
        if (account.isEmpty()) {
            throw new AccountNotFoundException("Account with that number doesn't exist", null);
        }
        BankAccount acc = account.get();
    
        if (acc.getAccountStatus() == AccountStatus.CLOSED) {
            throw new AccountNotActiveException("Account is currently closed");
        }

        if (acc.getAccountStatus() == AccountStatus.FROZEN) {
            throw new AccountFrozenException("Account is currently frozen, please contact the bank.");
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
        BankAccount acc = getOwnedActiveAccount(customer, accountNumber);
        validateAmount(amount);

        BigDecimal newBalance = acc.getBalance().add(amount);

        Transaction t = new Transaction();
        t.setTransactionType(TransactionType.DEPOSIT.name());
        t.setAmount(amount);
        t.setDestAccountId(acc.getAccountId());
        t.setDestBalanceAfter(newBalance);
        t.setInitiatedByCustomerId(customer.getCustomerId());

        accountDao.deposit(t);
        return newBalance;
    }


    public BigDecimal withdraw(Customer customer, long accountNumber, BigDecimal amount) {
        BankAccount acc = getOwnedActiveAccount(customer, accountNumber);
        validateAmount(amount);

        // Amount requested to withdraw exceeds available balance
        if (amount.compareTo(acc.getBalance()) > 0) {
            throw new InsufficientFundsException("You cannot withdraw more than what you have in balance");
        }

        BigDecimal newBalance = acc.getBalance().subtract(amount);

        Transaction t = new Transaction();
        t.setTransactionType(TransactionType.WITHDRAWAL.name());
        t.setAmount(amount);
        t.setSrcAccountId(acc.getAccountId());
        t.setSrcBalanceAfter(newBalance);
        t.setInitiatedByCustomerId(customer.getCustomerId());

        accountDao.withdraw(t);
        return newBalance;
    }


    // Regardless of own account to own account transfer or one account to another transfer
    // only the source account number needs to be checked in seems???
    public void transfer(Customer customer, long srcAccountNumber, long destAccountNumber, BigDecimal amount) {
        if (srcAccountNumber == destAccountNumber) {
            throw new IllegalArgumentException("Source and destination accounts must be different");
        }

        BankAccount srcAccount = getOwnedActiveAccount(customer, srcAccountNumber);
        validateAmount(amount);
        BankAccount destAccount = getActiveAccount(destAccountNumber);

        if (amount.compareTo(srcAccount.getBalance()) > 0) {
            throw new InsufficientFundsException("You cannot transfer more than what you have in balance");
        }

        BigDecimal srcNewBalance = srcAccount.getBalance().subtract(amount);
        BigDecimal destNewBalance = destAccount.getBalance().add(amount);

        Transaction t = new Transaction();
        t.setTransactionType(TransactionType.TRANSFER.name());
        t.setAmount(amount);
        t.setSrcAccountId(srcAccount.getAccountId());
        t.setDestAccountId(destAccount.getAccountId());
        t.setSrcBalanceAfter(srcNewBalance);
        t.setDestBalanceAfter(destNewBalance);
        t.setInitiatedByCustomerId(customer.getCustomerId());

        accountDao.transfer(t);
    }

    // Validates different accounts, amount, both ACTIVE (AccountFrozenException if FROZEN), funds.
    // Returns the saved transaction so the caller can link a note to it.
    public Transaction wireTransfer(Employee employee, long srcAccountNumber, long destAccountNumber, BigDecimal amount) {
        if (srcAccountNumber == destAccountNumber) {
            throw new IllegalArgumentException("Source and destination accounts must be different");
        }
        validateAmount(amount);

        BankAccount src = getActiveAccount(srcAccountNumber);
        BankAccount dest = getActiveAccount(destAccountNumber);

        if (amount.compareTo(src.getBalance()) > 0) {
            throw new InsufficientFundsException("Source account has insufficient funds");
        }

        Transaction t = new Transaction();
        t.setTransactionType(TransactionType.WIRE_TRANSFER.name());
        t.setAmount(amount);
        t.setSrcAccountId(src.getAccountId());
        t.setDestAccountId(dest.getAccountId());
        t.setSrcBalanceAfter(src.getBalance().subtract(amount));
        t.setDestBalanceAfter(dest.getBalance().add(amount));
        t.setInitiatedByEmployeeId(employee.getEmployeeId());

        return accountDao.wireTransfer(t);
    }


    public void freezeAccount(Employee employee, long accountNumber) {
        Optional<BankAccount> potentialAccount = accountDao.getAccountByNumber(accountNumber);
        if (potentialAccount.isEmpty()) {
            throw new AccountNotFoundException("Account with that number doesn't exist", null);
        }
        BankAccount acc = potentialAccount.get();

        if (acc.getAccountStatus() == AccountStatus.CLOSED) {
            throw new AccountNotActiveException("Can't freeze a closed account");
        }
        if (acc.getAccountStatus() == AccountStatus.FROZEN) {
            throw new AccountNotActiveException("Account is already frozen");
        }

        int rows = accountDao.updateStatus(accountNumber, AccountStatus.FROZEN, employee.getEmployeeId());
        if (rows == 0) {
            throw new AccountNotFoundException("Account could not be frozen", null);
        }
    }


    public void unfreezeAccount(Employee employee, long accountNumber) {
        BankAccount acc = getAccountByNumber(accountNumber);

        if (acc.getAccountStatus() != AccountStatus.FROZEN) {
            throw new AccountNotActiveException("Only frozen accounts can be unfrozen");
        }

        int rows = accountDao.updateStatus(accountNumber, AccountStatus.ACTIVE, employee.getEmployeeId());
        if (rows == 0) {
            throw new AccountNotFoundException("Account could not be unfrozen", null);
        }
    }

    // Lookup with no ownership check, for employee flows
    public BankAccount getAccountByNumber(long accountNumber) {
        return accountDao.getAccountByNumber(accountNumber)
            .orElseThrow(() -> new AccountNotFoundException("Account with that number doesn't exist", null));
    }

    // It's just here as a public method called by the Presentation layer
    public BankAccount getAccount(Customer customer, long accountNumber) {
        return getOwnedAccount(customer, accountNumber);
    }

    
    public List<Transaction> getTransactionHistory(Customer customer, long accountNumber,
        TransactionType type, LocalDate fromDate, LocalDate toDate
    ) {
        BankAccount acc = getOwnedAccount(customer, accountNumber);

        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("Start date can't be after end date");
        }

        if (type == null && fromDate == null && toDate == null) {
            return transactionDao.getAllTransactions(acc.getAccountId());
        }
        return transactionDao.getFilteredTransactions(acc.getAccountId(), type, fromDate, toDate);
    }

    public List<Transaction> getAllTransactions(UUID accountId)  {
        return transactionDao.getAllTransactions(accountId);
    }
}
