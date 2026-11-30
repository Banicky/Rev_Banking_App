package com.banking.app.presentations;

import com.banking.app.customExceptions.DataAccessException;
import com.banking.app.customExceptions.DuplicateEmailException;
import com.banking.app.models.Customer;
import com.banking.app.services.CustomerService;

// Menu for a logged in customer
public class CustomerMenu {
    private final Customer loggedInUser;
    private final CustomerService customerService;
    private final ConsoleInput input;

    public CustomerMenu(Customer loggedInUser, CustomerService customerService, ConsoleInput input) {
        this.loggedInUser = loggedInUser;
        this.customerService = customerService;
        this.input = input;
    }

    public void run() {
        while (true) {
            int choice = input.readChoice(
                "Welcome " + loggedInUser.getFirstName() + "\n"
                + "(1) Update Profile Information\n"
                + "(2) Open Checking Account\n"
                + "(3) Open Savings Account\n"
                + "(4) View Checking Balance\n"
                + "(5) View Savings Balance\n"
                + "(6) Close an Account\n"
                + "(7) Logout",
                1,
                7
            );

            switch (choice) {
                case 1 -> updateProfile();
                case 2, 3, 4, 5, 6 -> System.out.println("Not implemented yet");
                case 7 -> {
                    System.out.println("Logged out");
                    return;
                }
            }
        }
    }

    // Profile sub-menu: loops until the customer picks Back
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
                1, 6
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
}
