package com.reliaquest.api.service;

import com.reliaquest.api.client.EmployeeClient;
import com.reliaquest.api.exception.EmployeeDeletionException;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.model.CreateEmployeeRequest;
import com.reliaquest.api.model.Employee;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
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

    public Employee getEmployeeById(String id) {
        return employeeClient.getEmployeeById(id).orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    public int getHighestSalaryOfEmployees() {
        return getAllEmployees().stream()
                .map(Employee::salary)
                .filter(salary -> salary != null)
                .max(Integer::compareTo)
                .orElse(0);
    }

    public List<String> getTopTenHighestEarningEmployeeNames() {
        return getAllEmployees().stream()
                .sorted(Comparator.comparingInt((Employee e) -> e.salary() == null ? 0 : e.salary())
                        .reversed())
                .limit(10)
                .map(Employee::name)
                .toList();
    }

    public Employee createEmployee(CreateEmployeeRequest employeeInput) {
        return employeeClient.createEmployee(employeeInput);
    }

    public String deleteEmployeeById(String id) {
        Employee employee = getEmployeeById(id);
        boolean deleted = employeeClient.deleteEmployeeByName(employee.name());
        if (!deleted) {
            throw new EmployeeDeletionException(id);
        }
        return employee.name();
    }
}
