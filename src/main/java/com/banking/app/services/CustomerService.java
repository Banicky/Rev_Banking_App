package com.banking.app.services;

import com.banking.app.dataAccess.CustomerDAO;
import com.banking.app.models.Customer;
import com.banking.app.PasswordHasher;
import com.banking.app.customExceptions.DuplicateEmailException;
import java.util.Optional;

// Handles the input validation, trimming, email existence checking,
// password hashing etc..

public class CustomerService {

    private CustomerDAO customerDao;

    public CustomerService(CustomerDAO customerDao) {
        this.customerDao = customerDao;
    }
    
    public Customer register(
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        String password
    )
    {   

        firstName = firstName.trim();
        lastName = lastName.trim();
        email = email.trim();
        phoneNumber = phoneNumber.trim();

        if (firstName.isBlank() || lastName.isBlank() || email.isBlank() || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Fields cannot be blank");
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

}
