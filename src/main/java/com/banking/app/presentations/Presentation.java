package com.banking.app.presentations;

import java.util.Optional;

import com.banking.app.services.BankAccountService;
import com.banking.app.services.CustomerService;
import com.banking.app.services.EmployeeService;
import com.banking.app.customExceptions.DataAccessException;
import com.banking.app.customExceptions.DuplicateEmailException;
import com.banking.app.models.Customer;
import com.banking.app.models.Employee;

// The presentation layer manages all console-based interaction with the user.

// Responsibilities include:

// Displaying menus and available actions appropriate to the logged-in user's role (customer or employee)
// Reading and validating console input
// Displaying results and error messages
// Sending user requests to the service layer
// Avoiding direct database access and business logic

public class Presentation {

    private final ConsoleInput input = new ConsoleInput();
    private CustomerService customerService;
    private BankAccountService accountService;
    private EmployeeService employeeService;

    public Presentation(CustomerService customerService, BankAccountService accountService, EmployeeService employeeService) {
        this.customerService = customerService;
        this.accountService = accountService;
        this.employeeService = employeeService;
    }

    
    public void devLogin(String email, String password) {
        Optional<Customer> userRecord = customerService.login(email, password);
        if (userRecord.isPresent()) {
            new CustomerMenu(userRecord.get(), customerService, input, accountService).run();
        } else {
            System.out.println("Dev login failed");
        }
    }

    public void testEmployeeLogin(String email, String password) {
        Optional<Employee> employeeRecord = employeeService.login(email, password);
        if (employeeRecord.isPresent()) {
            new EmployeeMenu(employeeRecord.get(), employeeService, input).run();
        } else {
            System.out.println("Dev login failed");
        }
    }


    // Home menu
    public void start() {
        while (true) {
            int choice = input.readChoice(
                "Welcome to our banking app!\n"
                + "(1) Customer Login\n"
                + "(2) Customer Registration\n"
                + "(3) Employee Login\n"
                + "(4) Exit",
                1,
                4
            );

            switch (choice) {
                case 1 -> customerLogin();
                case 2 -> customerRegistration();
                case 3 -> employeeLogin();
                case 4 -> {
                    return;
                }
            }
        }
    }


    // Customer Login
    private void customerLogin() {
        String email = input.readLine("Enter Email: ");
        String password = input.readLine("Enter Password: ");

        Optional<Customer> userRecord = customerService.login(email, password);
        if (userRecord.isPresent()) {
            System.out.println("Customer Login Successful!");

            // Immediately switch to Customer menu when logged in and pass
            // in some shared variables
            new CustomerMenu(userRecord.get(), customerService, input, accountService).run();
        } else {
            System.out.println("Account credentials are incorrect or doesn't exist");
        }
    }


    // Customer Registration
    private void customerRegistration() {
        String firstName = input.readLine("Enter First Name: ");
        String lastName = input.readLine("Enter Last Name: ");
        String email = input.readLine("Enter an Email: ");
        String phoneNumber = input.readLine("Enter Phone Number: ");
        String password = input.readLine("Enter a Password: ");

        try {
            customerService.register(firstName, lastName, email, phoneNumber, password);
            System.out.println("Customer registration success!");

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());

        } catch (DuplicateEmailException e) {
            System.out.println(e.getMessage());

        } catch (DataAccessException e) {
            System.out.println(e.getMessage());

        } catch (Exception e) {
            System.out.println("General exception caught");
        }
    }


    private void employeeLogin() {
        String email = input.readLine("Enter Email: ");
        String password = input.readLine("Enter Password: ");

        try {
            Optional<Employee> employeeRecord = employeeService.login(email, password);
            if (employeeRecord.isPresent()) {
                System.out.println("Employee Login Successful!");
                // Run EmployeeMenu
                new EmployeeMenu(employeeRecord.get(), employeeService, input).run();

            } else {
                System.out.println("Employee credentials are incorrect or doesn't exist");
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

}
