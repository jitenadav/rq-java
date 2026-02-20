package com.reliaquest.api.client;

import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.ServerResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MockEmployeeClient implements EmployeeClient {

    private static final ParameterizedTypeReference<ServerResponse<List<Employee>>> EMPLOYEES_RESPONSE_TYPE =
            new ParameterizedTypeReference<>() {};
    private final RestClient employeeRestClient;

    @Override
    public List<Employee> getAllEmployees() {
        ServerResponse<List<Employee>> response = employeeRestClient.get().retrieve().body(EMPLOYEES_RESPONSE_TYPE);
        return Optional.ofNullable(response).map(ServerResponse::data).orElse(List.of());
    }
}
