package com.banking.app.dataAccess;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import com.banking.app.config.PostgresConnection;
import com.banking.app.customExceptions.DataAccessException;
import com.banking.app.models.Employee;

public class EmployeeDaoImpl implements EmployeeDAO {

    private Employee mapToEmployee(ResultSet rs) throws SQLException {
        Employee employee = new Employee();
        employee.setEmployeeId(rs.getObject("employee_id", UUID.class));
        employee.setFirstName(rs.getString("first_name"));
        employee.setLastName(rs.getString("last_name"));
        employee.setEmail(rs.getString("email"));
        employee.setActive(rs.getBoolean("active"));
        employee.setHashedPassword(rs.getString("password_hash"));
        employee.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        return employee;
    }

    public Optional<Employee> getEmployeeByEmail(String email) {
        String sql = """
            select * from employees
            where email = ?
        """;

        try (Connection conn = PostgresConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapToEmployee(rs));

            } else {
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException("Employee record could not be retrieved", e);
        }
    };

    
    public Optional<Employee> getEmployeeById(UUID employeeId) {
        return null;
    }

}
