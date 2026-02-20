package com.reliaquest.api.service;

import com.reliaquest.api.client.EmployeeClient;
import com.reliaquest.api.model.Employee;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeClient employeeClient;

    public List<Employee> getAllEmployees() {
        return employeeClient.getAllEmployees();
    }

    public List<Employee> getEmployeesByNameSearch(String searchString) {
        String search = searchString == null ? "" : searchString.toLowerCase();
        return getAllEmployees().stream()
                .filter(employee ->
                        employee.name() != null && employee.name().toLowerCase().contains(search))
                .toList();
    }
}
