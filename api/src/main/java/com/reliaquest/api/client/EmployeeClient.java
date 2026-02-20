package com.reliaquest.api.client;

import com.reliaquest.api.model.Employee;

import java.util.List;

public interface EmployeeClient {
    List<Employee> getAllEmployees();
}
