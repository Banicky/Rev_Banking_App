package com.banking.app.dataAccess;

import java.util.Optional;
import java.util.UUID;

import com.banking.app.models.Employee;

public interface EmployeeDAO {

    Optional<Employee> getEmployeeByEmail(String email);

    Optional<Employee> getEmployeeById(UUID employeeId);

}
