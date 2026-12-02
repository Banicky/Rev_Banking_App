package com.banking.app.presentations;

import com.banking.app.customExceptions.DataAccessException;
import com.banking.app.customExceptions.DuplicateEmailException;
import com.banking.app.customExceptions.RestrictedAccessException;
import com.banking.app.models.AccountType;
import com.banking.app.models.Customer;
import com.banking.app.models.Transaction;
import com.banking.app.models.TransactionType;
import com.banking.app.services.BankAccountService;
import com.banking.app.services.CustomerService;
import com.banking.app.models.BankAccount;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

// Menu for a logged in customer
public class CustomerMenu {
    private final Customer loggedInUser;
    private final CustomerService customerService;
    private final BankAccountService accountService;
    private final ConsoleInput input;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public CustomerMenu(Customer loggedInUser, CustomerService customerService, ConsoleInput input, BankAccountService accountService) {
        this.loggedInUser = loggedInUser;
        this.customerService = customerService;
        this.accountService = accountService;
        this.input = input;
    }

    public void run() {
        while (true) {
            int choice = input.readChoice(
                "Welcome " + loggedInUser.getFirstName() + "\n"
                + "(1) Update Profile Information\n"
                + "(2) Open Checking Account\n"
                + "(3) Open Savings Account\n"
                + "(4) View Accounts\n"
                + "(5) Deposit\n"
                + "(6) Withdraw\n"
                + "(7) Close Account\n"
                + "(8) Transfer Money\n"
                + "(9) View Transaction History\n"
                + "(10) Logout",
                1,
                10
            );

            switch (choice) {
                case 1 -> updateProfile();
                case 2 -> openCheckingAccount();
                case 3 -> openSavingsAccount();
                case 4 -> viewAllAccounts();
                case 5 -> depositMoney();
                case 6 -> withdrawMoney();
                case 7 -> updateAccountStatus();
                case 8 -> transferMoney();
                case 9 -> viewTransactions();
                case 10 -> {
                    System.out.println("Logged out");
                    return;
                }
            }
        }
    }

    // Update profile info sub-menu
    private void updateProfile() {
        while (true) {
            int choice = input.readChoice(
                "Profile Info Change\n"
                + "(1) Update First Name\n"
                + "(2) Update Last Name\n"
                + "(3) Update Email\n"
                + "(4) Update Phone Number\n"
                + "(5) Update Password\n"
                + "(6) <- Back",
                1,
                6
            );

            try {
                switch (choice) {
                    case 1 -> {
                        String newVal = input.readLine("Enter New First Name: ");
                        if (customerService.updateGeneralInfo(loggedInUser, "first_name", newVal)) {
                            loggedInUser.setFirstName(newVal);
                        }
                    }

                    case 2 -> {
                        String newVal = input.readLine("Enter New Last Name: ");
                        if (customerService.updateGeneralInfo(loggedInUser, "last_name", newVal)) {
                            loggedInUser.setLastName(newVal);
                        }
                    }

                    case 3 -> {
                        String newVal = input.readLine("Enter New Email: ");
                        if (customerService.updateGeneralInfo(loggedInUser, "email", newVal)) {
                            loggedInUser.setEmail(newVal);
                        }
                    }

                    case 4 -> {
                        String newVal = input.readLine("Enter New Phone Number: ");
                        if (customerService.updateGeneralInfo(loggedInUser, "phone", newVal)) {
                            loggedInUser.setPhoneNumber(newVal);
                        }
                    }

                    case 5 -> {
                        String newVal = input.readLine("Enter New Password: ");
                        customerService.updateGeneralInfo(loggedInUser, "password_hash", newVal);
                    }

                    case 6 -> {
                        return;
                    }
                }

            } catch (DuplicateEmailException | IllegalArgumentException | DataAccessException e) {
                System.out.println(e.getMessage());
            }
        }
    }


    public void openCheckingAccount() {
        try {
            accountService.openAccount(loggedInUser, AccountType.CHECKING);
            System.out.println("Checkings account created successfully!");

        } catch (DataAccessException e) {
            System.out.println(e.getMessage());
        }
    }


    public void openSavingsAccount() {
        try {
            accountService.openAccount(loggedInUser, AccountType.SAVINGS);
            System.out.println("Savings account created successfully!");

        } catch (DataAccessException e) {
            System.out.println(e.getMessage());
        }
    }


    public void viewAllAccounts() {
        System.out.println("");
        System.out.println("Your Accounts");

        // Prints in a very specific format to handle spacing
        System.out.printf("%-11s %-10s %-12s %-8s%n", "Account #", "Type", "Balance", "Status");

        try {
            List<BankAccount> accountList = accountService.getAllAccounts(loggedInUser);
            for (BankAccount acc : accountList) {
                System.out.printf("%-11d %-10s $%-,11.2f %-8s%n",
                acc.getAccountNumber(), acc.getAccountType(), acc.getBalance(), acc.getAccountStatus());
            }

        } catch (DataAccessException e) {
            System.out.println(e.getMessage());
        }
    }

    
    public void updateAccountStatus() {
        System.out.println("Enter account number that you want to close");
        long userInputInt = input.readLineAsInt("Enter number: ");
        try {
            int result = accountService.closeAccount(userInputInt, loggedInUser);
            if (result > 0) {
                System.out.println("Account status successfully updated");
            } else {
                System.out.println("0 rows were updated");
            }

        } catch (DataAccessException | RestrictedAccessException e) {
            System.out.println(e.getMessage());
        }
    }


    // Catching generic exception is not the best practice here
    // but I'll keep it for now since there's so much potential exeptions!!!
    public void depositMoney() {
        this.viewAllAccounts();
        System.out.println("Enter account number you want to deposit money into");
        long userInputInt = input.readLineAsInt("Enter number: ");
        BigDecimal userInputAmount = input.readLineAsBigDecimal("Enter amount: ");
        
        try {
            BigDecimal newBalance = accountService.deposit(loggedInUser, userInputInt, userInputAmount);
            System.out.printf("Deposited $%,.2f | New balance: $%,.2f%n", userInputAmount, newBalance);

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }


    public void withdrawMoney () {
        this.viewAllAccounts();
        System.out.println("Enter account number you want to withdraw money from");
        long userInputInt = input.readLineAsInt("Enter number: ");
        BigDecimal userInputAmount = input.readLineAsBigDecimal("Enter amount: ");

        try {
            BigDecimal amountWithdrawn = accountService.withdraw(loggedInUser, userInputInt, userInputAmount);
            System.out.printf("Withdrew $%,.2f | New balance: $%,.2f%n", userInputAmount, amountWithdrawn);

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }


    public void transferMoney() {
        this.viewAllAccounts();
        long srcAccountNumber = input.readLineAsInt("Enter source account number: ");
        long destAccountNumber = input.readLineAsInt("Enter destination account number: ");
        BigDecimal userInputAmount = input.readLineAsBigDecimal("Enter amount: ");

        try {
            accountService.transfer(loggedInUser, srcAccountNumber, destAccountNumber, userInputAmount);
            System.out.printf("Transferred $%,.2f from account#%d to account#%d%n",
                userInputAmount, srcAccountNumber, destAccountNumber
            );

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }


    private void printTransactions(List<Transaction> transactions, UUID accountId) {
        System.out.printf("%-17s %-14s %-14s %-14s%n", "Date", "Type", "Amount", "Balance After");
        
        for (Transaction t : transactions) {
                boolean outgoing = accountId.equals(t.getSrcAccountId());
                BigDecimal balanceAfter = outgoing ? t.getSrcBalanceAfter() : t.getDestBalanceAfter();
                String amount = (outgoing ? "-" : "+") + String.format("$%,.2f", t.getAmount());

                System.out.printf("%-17s %-14s %-14s $%,-13.2f%n",
                    t.getCreatedAt().format(DATE_FMT), t.getTransactionType(), amount, balanceAfter);
            }
    }


    public void viewTransactions() {
        while (true) {
            int choice = input.readChoice(
                """
                How would you like to view your transaction history?
                (1) View all
                (2) View with filter on transaction type
                (3) View with filter on date
                (4) <- Back""",
                1,
                4
            );

            switch (choice) {
                case 1 -> {
                    try {   
                        viewAllAccounts();
                        System.out.println("Enter the account number you want to view transactions for");
                        long accountNumber = input.readLineAsInt("Enter account number: ");
                        List<Transaction> result = accountService.getTransactionHistory(loggedInUser, accountNumber, null, null, null);
                        
                        printTransactions(result, accountService.getAccount(loggedInUser, accountNumber).getAccountId());

                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                    }
                }

                case 2 -> {
                    try {
                        viewAllAccounts();
                        System.out.println("Enter the account number you want to view transactions for");
                        long accountNumber = input.readLineAsInt("Enter account number: ");

                        // Build the type menu from the enum so new types show up automatically
                        TransactionType[] types = TransactionType.values();
                        StringBuilder prompt = new StringBuilder("Select a transaction type");
                        for (int i = 0; i < types.length; i++) {
                            prompt.append("\n(").append(i + 1).append(") ").append(types[i].name());
                        }
                        int typeChoice = input.readChoice(prompt.toString(), 1, types.length);
                        TransactionType selectedType = types[typeChoice - 1];

                        List<Transaction> result = accountService.getTransactionHistory(
                            loggedInUser, accountNumber, selectedType, null, null);

                        printTransactions(result, accountService.getAccount(loggedInUser, accountNumber).getAccountId());

                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                    }
                }

                case 3 -> {
                    try {
                        viewAllAccounts();
                        System.out.println("Enter the account number you want to view transactions for");
                        long accountNumber = input.readLineAsInt("Enter account number: ");

                        System.out.println("Enter dates as yyyy-MM-dd. Leave blank for no limit.");
                        LocalDate fromDate = input.readLineAsOptionalDate("From date: ");
                        LocalDate toDate = input.readLineAsOptionalDate("To date: ");

                        List<Transaction> result = accountService.getTransactionHistory(
                            loggedInUser, accountNumber, null, fromDate, toDate);

                        printTransactions(result, accountService.getAccount(loggedInUser, accountNumber).getAccountId());

                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                    }
                }

                case 4 -> {return;}
            }
        }
    }

}
