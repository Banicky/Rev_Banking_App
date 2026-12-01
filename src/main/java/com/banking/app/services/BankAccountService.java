package com.banking.app.services;

import java.math.BigDecimal;

import com.banking.app.customExceptions.RestrictedAccessException;
import com.banking.app.dataAccess.BankAccountDAO;
import com.banking.app.models.AccountStatus;
import com.banking.app.models.AccountType;
import com.banking.app.models.BankAccount;
import com.banking.app.models.Customer;
import java.util.List;
import java.util.Optional;

public class BankAccountService {

    private BankAccountDAO accountDao;

    public BankAccountService(BankAccountDAO accountDao) {
        this.accountDao = accountDao;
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


    public int closeAccount(long userInputInt, Customer customer) {
        // check if customer owns that account
        Optional<BankAccount> account = accountDao.getAccountByNumber(userInputInt);
        if (account.isPresent()) {
            if (account.get().getCustomerId().equals(customer.getCustomerId())) {
                int result = accountDao.close(userInputInt, AccountStatus.CLOSED);
                return result;
            } else {
                throw new RestrictedAccessException("You can only update your own accounts!", null);
            }

        } else {
            return 0;
        }
    }

}
