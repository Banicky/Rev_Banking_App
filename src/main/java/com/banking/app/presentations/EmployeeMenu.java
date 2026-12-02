package com.banking.app.presentations;

import com.banking.app.models.Customer;
import com.banking.app.models.Employee;
import com.banking.app.models.Transaction;
import com.banking.app.services.EmployeeService;

import java.util.Optional;
import java.util.List;
import com.banking.app.models.BankAccount;

public class EmployeeMenu {
    private final Employee loggedInEmployee;
    private final EmployeeService employeeService;
    private final ConsoleInput input;

    public EmployeeMenu(Employee loggedInEmployee, EmployeeService employeeService, ConsoleInput input) {
        this.loggedInEmployee = loggedInEmployee;
        this.employeeService = employeeService;
        this.input = input;
    }

    public void run() {
        while (true) {
            int choice = input.readChoice(
                "Welcome " + loggedInEmployee.getFirstName() + " (Employee)\n"
                + "(1) Search Customer\n"
                + "(2) Logout",
                1,
                2
            );

            switch (choice) {
                case 1 -> searchCustomer();
                case 2 -> {
                    System.out.println("Logged out");
                    return;
                }
            }
        }
    }

    private void searchCustomer() {
        try {
            String inputEmail = input.readLine("Enter a customer email: ");
            Optional<Customer> potentialCustomer = employeeService.searchCustomerByEmail(loggedInEmployee, inputEmail);
            if (potentialCustomer.isPresent()) {
                customerMenu(potentialCustomer.get());
            } else {
                System.out.println("Customer record not found");
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    // Sub-menu for the customer found by searchCustomer()
    private void customerMenu(Customer customer) {
        while (true) {
            int choice = input.readChoice(
                String.format(
                    """
                    Customer: %s
                    Email: %s
                    Phone: %s
                    (1) View Accounts
                    (2) View Account Transaction History
                    (3) <- Back""",
                    customer.getFirstName(),
                    customer.getEmail(),
                    customer.getPhoneNumber()
                ),
                1,
                3
            );

            // Encompassing try catch so exceptions don't just end the loop
            try {
                switch (choice) {
                    case 1 -> viewCustomerAccounts(customer);
                    case 2 -> viewAccountTransactions(customer);
                    case 3 -> {
                        return;
                    }
                }
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }

        }
    }

    private void viewCustomerAccounts(Customer customer) {
        List<BankAccount> result = employeeService.getCustomerAccounts(loggedInEmployee, customer);

        // Result display formatting
        System.out.println("");
        System.out.printf("%s %s's Accounts%n", customer.getFirstName(), customer.getLastName());

        if (result.isEmpty()) {
            System.out.println("This customer has no accounts to show");
            return;
        }

        System.out.printf("%-11s %-10s %-12s %-8s%n", "Account #", "Type", "Balance", "Status");
        for (BankAccount acc : result) {
            System.out.printf("%-11d %-10s $%-,11.2f %-8s%n",
            acc.getAccountNumber(), acc.getAccountType(), acc.getBalance(), acc.getAccountStatus());
        }
    }

    private void viewAccountTransactions(Customer customer) {
        viewCustomerAccounts(customer);

        long accountNumber = input.readLineAsInt("Enter account number: ");
        List<Transaction> result = employeeService.getAccountTransactions(
            loggedInEmployee, customer, accountNumber, null, null, null
        );

        TransactionPrinter.print(result, employeeService.getOneCustomerAccount(loggedInEmployee, customer, accountNumber).getAccountId());
    }

}
