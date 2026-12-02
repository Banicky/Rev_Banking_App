package com.banking.app.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.banking.app.PasswordHasher;
import com.banking.app.customExceptions.AccountNotActiveException;
import com.banking.app.customExceptions.RestrictedAccessException;
import com.banking.app.dataAccess.CustomerDAO;
import com.banking.app.dataAccess.EmployeeDAO;

import com.banking.app.models.BankAccount;
import com.banking.app.models.Customer;
import com.banking.app.models.Employee;
import com.banking.app.models.Transaction;
import com.banking.app.models.TransactionType;


public class EmployeeService {

    private EmployeeDAO employeeDao;
    private CustomerDAO customerDao;
    private BankAccountService bankAccountService;

    public EmployeeService(
        EmployeeDAO employeeDao,
        CustomerDAO customerDao,
        BankAccountService bankAccountService
    )
    {
        this.employeeDao = employeeDao;
        this.customerDao = customerDao;
        this.bankAccountService = bankAccountService;
    }


    public Optional<Employee> login(String email, String password) {
        if (email.isBlank() || password.isBlank()) {
            throw new IllegalArgumentException("Fields cannot be blank");
        }
        email = email.strip();

        Optional<Employee> potentialEmployee = employeeDao.getEmployeeByEmail(email);
        if (potentialEmployee.isPresent()) {
            Employee employee = potentialEmployee.get();
            if (!employee.isActive()) {
                return Optional.empty();
            }

            if (PasswordHasher.checkPassword(password, employee.getHashedPassword())) {
                return potentialEmployee;
            }
        } 

        return Optional.empty();
    }


    // Returns a customer object after looking up its record
    public Optional<Customer> searchCustomerByEmail(Employee employee, String email) {
        requireEmployee(employee);

        if (email.isBlank()) {
            throw new IllegalArgumentException("Fields cannot be blank");
        }

        return customerDao.getCustomerByEmail(email);
    }

    // Gets all accounts and balances for a customer
    public List<BankAccount> getCustomerAccounts(Employee employee, Customer customer) {
        requireEmployee(employee);
        return bankAccountService.getAllAccounts(customer);
    }

    // Gets a single customer account
    public BankAccount getOneCustomerAccount(Employee employee, Customer customer, long accountNumber) {
        requireEmployee(employee);
        return bankAccountService.getAccount(customer, accountNumber);
    }

    // Uses same transaction querying system as BankAccountService
    public List<Transaction> getAccountTransactions(Employee employee, Customer customer, long accountNumber,
        TransactionType type, LocalDate fromDate, LocalDate toDate
    ) {
        requireEmployee(employee);
        return bankAccountService.getTransactionHistory(customer, accountNumber, type, fromDate, toDate);
    }

    // Check if employee account is null or inactive
    private void requireEmployee(Employee employee) {
        if (employee == null || !employee.isActive()) {
            throw new RestrictedAccessException("Employee access only", null);
        }
    }

}
