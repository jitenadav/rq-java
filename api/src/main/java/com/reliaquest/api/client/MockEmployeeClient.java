package com.reliaquest.api.client;

import com.reliaquest.api.model.Employee;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
@RequiredArgsConstructor
public class MockEmployeeClient implements EmployeeClient {

    private final RestClient employeeRestClient;

    @Override
    public List<Employee> getAllEmployees() {
        return null;
    }
}
