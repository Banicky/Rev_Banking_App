package com.banking.app.dataAccess;

import com.banking.app.models.Customer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import com.banking.app.config.PostgresConnection;
import com.banking.app.customExceptions.DataAccessException;

public class CustomerDAOImpl implements CustomerDAO {

    // Helper method for mapping a record from customers db table 
    // to a Customer object
    private Customer mapToCustomer(ResultSet rs) throws SQLException {
        Customer customer = new Customer();
        customer.setCustomerId(rs.getObject("customer_id", UUID.class));
        customer.setFirstName(rs.getString("first_name"));
        customer.setLastName(rs.getString("last_name"));
        customer.setEmail(rs.getString("email"));
        customer.setPhoneNumber(rs.getString("phone"));
        customer.setHashedPassword(rs.getString("password_hash"));
        customer.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        customer.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));
        return customer;
    }


    @Override 
    public Customer createCustomer(Customer customer) {
        String sql = """
            insert into customers (first_name, last_name, email, phone, password_hash)
            values (?, ?, ?, ?, ?)
            returning *
        """;

        // Both the database connection and prepared statement leaves resources open
        // so enclosing them in try-with-resources accounts for that
        try (Connection conn = PostgresConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getFirstName());
            ps.setString(2, customer.getLastName());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getPhoneNumber());
            ps.setString(5, customer.getHashedPassword());

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                customer.setCustomerId(rs.getObject("customer_id", UUID.class));
                customer.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
                customer.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));
            }

        } catch (SQLException e) {
            throw new DataAccessException("Couldn't register a new customer", e);
        }

        return customer;
    }


    @Override 
    public Optional<Customer> getCustomerByEmail(String email) {
        String sql = """
            select * from customers
            where email = ?
        """;

        try (Connection conn = PostgresConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapToCustomer(rs));
            }

        } catch (SQLException e) {
            throw new DataAccessException("Failed to get user record by email", e);
        }

        return Optional.empty();
    }


    @Override 
    public boolean update(UUID id, String columnName, String newVal) {
        String sql = String.format(
            """
            update customers 
            set %s = ?
            where customer_id = ?
            """,
            columnName
        );

        try (Connection conn = PostgresConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newVal);
            ps.setObject(2, id);

            // true if we updated non-zero rows, false otherwise
            int result = ps.executeUpdate();
            return result > 0;  

        } catch (SQLException e) {
            throw new DataAccessException("Unable to update customer info", e);
        }

    }

}
