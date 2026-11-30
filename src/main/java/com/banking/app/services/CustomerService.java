package com.banking.app.services;

import com.banking.app.dataAccess.CustomerDAO;
import com.banking.app.models.Customer;
import com.banking.app.PasswordHasher;
import com.banking.app.customExceptions.DuplicateEmailException;
import java.util.Optional;
import java.util.UUID;

// Handles the input validation, trimming, email existence checking,
// password hashing etc..

public class CustomerService {

    private CustomerDAO customerDao;

    public CustomerService(CustomerDAO customerDao) {
        this.customerDao = customerDao;
    }

    // Helper method to check if a user input field has any leading / trailing whitespace
    private boolean strippedField(String field) {
        if (field.equals(field.strip())) {
            return true;
        }
        return false;
    }
    
    public Customer register(
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        String password
    )
    {   

        if (firstName.isBlank() || lastName.isBlank() || email.isBlank() || phoneNumber.isBlank()
            || password.isBlank()
        ) {
            throw new IllegalArgumentException("Fields cannot be blank");
        }

        if (!strippedField(firstName) || !strippedField(lastName) || !strippedField(email)
            || !strippedField(phoneNumber) || !strippedField(password)
        ) {
            throw new IllegalArgumentException("Fields cannot have leading or trailing whitespaces");
        }

        // customerId, createdAt, and updatedAt will be handled
        // by postgresql so we don't need to include them here

        Customer customer = new Customer();

        customer.setFirstName(firstName);

        customer.setLastName(lastName);

        // Ensure email doesn't already exist in database
        if (customerDao.getCustomerByEmail(email).isPresent()) {
            throw new DuplicateEmailException(email);
        }
        customer.setEmail(email);

        customer.setPhoneNumber(phoneNumber);

        customer.setHashedPassword(PasswordHasher.hash(password));

        Customer result = customerDao.createCustomer(customer);

        return result;
    }


    public Optional<Customer> login(String email, String password) {
        Optional<Customer> optCustomer = customerDao.getCustomerByEmail(email);
        if (optCustomer.isPresent()) {
            String hashedPassword = optCustomer.get().getHashedPassword();
            if (PasswordHasher.checkPassword(password, hashedPassword)) {
                return optCustomer;
            }
        }
        return Optional.empty();
    }
    

    public boolean updateGeneralInfo(Customer customer, String columnName, String newVal) {
        UUID id = customer.getCustomerId();

        if (newVal.isBlank()) {
            throw new IllegalArgumentException("Fields cannot be blank");
        }

        if (!strippedField(newVal)) {
            throw new IllegalArgumentException("Fields cannot have leading or trailing whitespaces");
        }

        if (columnName.equals("email")) {
            if (customerDao.getCustomerByEmail(newVal).isPresent()) {
                throw new DuplicateEmailException(newVal);
            }
        }

        if (columnName.equals("password_hash")) {
            newVal = PasswordHasher.hash(newVal);
        }

        boolean updateResults = customerDao.update(id, columnName, newVal);
        return updateResults;
    }

}
