package com.banking.app.presentations;

import com.banking.app.models.Customer;
import com.banking.app.models.Employee;
import com.banking.app.models.NoteCategory;
import com.banking.app.models.Transaction;
import com.banking.app.services.EmployeeService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;
import java.util.List;

import com.banking.app.customExceptions.NoteSaveException;
import com.banking.app.models.AccountNote;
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
                + "(2) Search Notes\n"
                + "(3) Logout",
                1,
                3
            );

            switch (choice) {
                case 1 -> searchCustomer();
                case 2 -> searchNotes();
                case 3 -> {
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

    private void searchNotes() {
        try {
            String tagsLine = input.readLine("Enter tags, comma separated (optional): ");
            List<String> tags = Arrays.asList(tagsLine.split(","));

            List<AccountNote> allNotes = employeeService.getNotes(loggedInEmployee, tags);
            NotePrinter.print(allNotes);   
            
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
                    (3) Wire Transfer
                    (4) Freeze Account
                    (5) Unfreeze Account
                    (6) Add Note
                    (7) View Account Notes
                    (8) View Account Notes with Filters
                    (9) Flag Suspicious Bank Account
                    (10) <- Back""",
                    customer.getFirstName(),
                    customer.getEmail(),
                    customer.getPhoneNumber()
                ),
                1,
                10
            );

            // Encompassing try catch so exceptions don't just end the loop
            try {
                switch (choice) {
                    case 1 -> viewCustomerAccounts(customer);
                    case 2 -> viewAccountTransactions(customer);
                    case 3 -> wireTransfer(customer);
                    case 4 -> freezeAccount(customer);
                    case 5 -> unfreezeAccount(customer);
                    case 6 -> addNote(customer);
                    case 7 -> viewAccountNotes(customer);
                    case 8 -> viewFilteredAccountNotes(customer);
                    case 9 -> flagSuspiciousActivity(customer);
                    case 10 -> {
                        return;
                    }
                }
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }

        }
    }

    // Mainly used as QOL helper method to re-display all bank accounts
    // for a customer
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

    // Prompt src/dest account, amount, required note, tags
    private void wireTransfer(Customer customer) {
        viewCustomerAccounts(customer);

        long src = input.readLineAsInt("Enter source account number: ");
        long dest = input.readLineAsInt("Enter destination account number: ");
        BigDecimal amount = input.readLineAsBigDecimal("Enter amount: ");

        String note = input.readLine("Enter note (required): ");
        String tagsLine = input.readLine("Enter tags, comma separated (at least one): ");
        List<String> tags = Arrays.asList(tagsLine.split(","));

        try {
            employeeService.wireTransfer(loggedInEmployee, src, dest, amount, note, tags);
            System.out.printf("Wire transfer of $%,.2f from account#%d to account#%d completed%n", amount, src, dest);

        } catch (NoteSaveException e) {
            System.out.println(e.getMessage());
        }
    }

    private void freezeAccount(Customer customer) {
        viewCustomerAccounts(customer);

        System.out.println("Enter the bank account number you want to freeze");
        long accountNumber = input.readLineAsInt("Enter account number: ");

        try {
            employeeService.freezeAccount(loggedInEmployee, accountNumber);
            System.out.printf("Account#%d has been frozen%n", accountNumber);

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }


    private void unfreezeAccount(Customer customer) {
        viewCustomerAccounts(customer);

        System.out.println("Enter the bank account number you want to unfreeze");
        long accountNumber = input.readLineAsInt("Enter account number: ");

        String note = input.readLine("Enter note (required): ");
        String tagsLine = input.readLine("Enter tags, comma separated (at least one): ");
        List<String> tags = Arrays.asList(tagsLine.split(","));

        try {
            employeeService.unfreezeAccount(loggedInEmployee, accountNumber, note, tags);
            System.out.printf("Account#%d has been unfrozen%n", accountNumber);

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }


    // Prompt account number, category (from NoteCategory.java), note and tags
    private void addNote(Customer customer) {
        viewCustomerAccounts(customer);
        long accountNumber = input.readLineAsInt("Enter account number: ");

        // Build the category menu from the enum 
        NoteCategory[] categories = NoteCategory.values();
        StringBuilder prompt = new StringBuilder("Select a note category");
        for (int i = 0; i < categories.length; i++) {
            prompt.append("\n(").append(i + 1).append(") ").append(categories[i].name());
        }
        
        int categoryChoice = input.readChoice(prompt.toString(), 1, categories.length);
        NoteCategory category = categories[categoryChoice - 1];

        String noteText = input.readLine("Enter note (required): ");
        String tagsLine = input.readLine("Enter tags, comma separated (at least one): ");
        List<String> tags = Arrays.asList(tagsLine.split(","));

        try {
            employeeService.addNote(loggedInEmployee, accountNumber, category, noteText, tags);
            System.out.printf("Note added to account#%d%n", accountNumber);

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    // Kinda like addNote() but is auto-filled to have suspicious-activity tag,
    // SUSPICIOUS_ACTIVITY category, and can attach a transaction_id to it
    private void flagSuspiciousActivity(Customer customer) {
        viewCustomerAccounts(customer);
        long accountNumber = input.readLineAsInt("Enter account number: ");
        String noteText = input.readLine("Enter note (required): ");
        String optionalTransactionId = input.readLine("Enter transaction id (optional): ").strip();
        UUID relatedTransactionId = null;
        if (!optionalTransactionId.isBlank()) {
            relatedTransactionId = UUID.fromString(optionalTransactionId);
        }

        try {
            employeeService.flagSuspiciousActivity(loggedInEmployee, accountNumber, noteText, relatedTransactionId);
            System.out.printf("Account#%d has been flagged for suspicious activity%n", accountNumber);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private void viewAccountNotes(Customer customer) {
        viewCustomerAccounts(customer);
        long accountNumber = input.readLineAsInt("Enter account number: ");
        List<AccountNote> allNotes = employeeService.getAccountNotes(loggedInEmployee, accountNumber);
        NotePrinter.print(allNotes);
    }

    // viewAccountNotes but with filters on tag, author, and date ranges
    private void viewFilteredAccountNotes(Customer customer) {
        viewCustomerAccounts(customer);
        long accountNumber = input.readLineAsInt("Enter account number: ");
        String tag = input.readLine("Enter tag to filter on (optional): ");

        String authorEmployeeIdStr = input.readLine("Enter author employee id to filter on (optional): ").strip();
        UUID authorEmployeeId = null;
        if (!authorEmployeeIdStr.isBlank()) {
            authorEmployeeId = UUID.fromString(authorEmployeeIdStr);
        }

        // readLineAsOptionalDate already handles the empty input case, converting to null
        LocalDate fromDate = input.readLineAsOptionalDate("Enter 'from' date (optional): ");
        LocalDate toDate = input.readLineAsOptionalDate("Enter 'to' date (optional): ");

        List<AccountNote> allNotes = employeeService.getFilteredAccountNotes(loggedInEmployee, accountNumber, tag, authorEmployeeId, fromDate, toDate);
        NotePrinter.print(allNotes);
    }

    // Print the whole transaction history for a bank account
    private void viewAccountTransactions(Customer customer) {
        viewCustomerAccounts(customer);

        long accountNumber = input.readLineAsInt("Enter account number: ");
        List<Transaction> result = employeeService.getAccountTransactions(
            loggedInEmployee, customer, accountNumber, null, null, null
        );

        TransactionPrinter.print(result, employeeService.getOneCustomerAccount(loggedInEmployee, customer, accountNumber).getAccountId(), true);
    }
}
