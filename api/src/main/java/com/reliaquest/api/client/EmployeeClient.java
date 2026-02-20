package com.reliaquest.api.client;

import com.reliaquest.api.model.CreateEmployeeRequest;
import com.reliaquest.api.model.Employee;

import java.util.List;
import java.util.Optional;

public interface EmployeeClient {
    List<Employee> getAllEmployees();

    Optional<Employee> getEmployeeById(String id);

    Employee createEmployee(CreateEmployeeRequest request);

    boolean deleteEmployeeByName(String name);
}
