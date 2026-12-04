// package com.banking.app;

// import org.junit.jupiter.api.Test;
// import static org.junit.jupiter.api.Assertions.*;
// import org.junit.jupiter.params.ParameterizedTest;
// import org.junit.jupiter.params.provider.*;

// import com.banking.app.dataAccess.CustomerDAO;
// import com.banking.app.models.Customer;
// import com.banking.app.services.CustomerService;
// import java.util.*;

// public class CustomerServiceTest {

//     public static class FakeCustomerDAO implements CustomerDAO {
//         public Customer saved;
//         Map<String, Customer> emailMap = new HashMap<>();

//         @Override 
//         public Customer createCustomer(Customer customer) {
//             saved = customer;
//             saved.setCustomerId(UUID.randomUUID());
//             return customer;
//         }

//         @Override 
//         public Optional<Customer> getCustomerByEmail(String email) {
//             return Optional.ofNullable(emailMap.get(email));
//         }
//     }

//     @Test
//     void register_trimNames() {
//         FakeCustomerDAO fakeDao = new FakeCustomerDAO();
//         CustomerService service = new CustomerService(fakeDao);

//         service.register(
//             "  Joe  ",
//             " Boe    ",
//             "joe@test.com",
//             "1112223334",
//             "Password1!"
//         );

//         assertEquals("Joe", fakeDao.saved.getFirstName());
//         assertEquals("Boe", fakeDao.saved.getLastName());
//     }

    
// }
