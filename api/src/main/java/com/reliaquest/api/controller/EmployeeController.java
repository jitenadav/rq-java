package com.reliaquest.api.controller;

import com.reliaquest.api.model.CreateEmployeeRequest;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/employee")
@RequiredArgsConstructor
public class EmployeeController implements IEmployeeController<Employee, CreateEmployeeRequest> {


    @Override
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return (ResponseEntity<List<Employee>>) ResponseEntity.ok();
    }

    @Override
    public ResponseEntity<List<Employee>> getEmployeesByNameSearch(String searchString) {
        return (ResponseEntity<List<Employee>>) ResponseEntity.ok();
    }

    @Override
    public ResponseEntity<Employee> getEmployeeById(String id) {
        return (ResponseEntity<Employee>) ResponseEntity.ok();
    }

    @Override
    public ResponseEntity<Integer> getHighestSalaryOfEmployees() {
        return (ResponseEntity<Integer>) ResponseEntity.ok();
    }

    @Override
    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames() {
        return (ResponseEntity<List<String>>) ResponseEntity.ok();
    }

    @Override
    public ResponseEntity<Employee> createEmployee(@RequestBody CreateEmployeeRequest employeeInput) {
        return (ResponseEntity<Employee>) ResponseEntity.ok();
    }

    @Override
    public ResponseEntity<String> deleteEmployeeById(String id) {
        return (ResponseEntity<String>) ResponseEntity.ok();
    }
}
