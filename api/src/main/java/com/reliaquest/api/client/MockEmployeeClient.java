package com.reliaquest.api.client;

import com.reliaquest.api.exception.DownstreamServiceException;
import com.reliaquest.api.model.CreateEmployeeRequest;
import com.reliaquest.api.model.DeleteEmployeeRequest;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.ServerResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

@Component
@RequiredArgsConstructor
public class MockEmployeeClient implements EmployeeClient {

    private static final ParameterizedTypeReference<ServerResponse<List<Employee>>> EMPLOYEES_RESPONSE_TYPE =
            new ParameterizedTypeReference<>() {
            };
    private static final ParameterizedTypeReference<ServerResponse<Employee>> EMPLOYEE_RESPONSE_TYPE =
            new ParameterizedTypeReference<>() {
            };
    private static final ParameterizedTypeReference<ServerResponse<Boolean>> DELETE_RESPONSE_TYPE =
            new ParameterizedTypeReference<>() {
            };
    private final RestClient employeeRestClient;
    private final RetryTemplate employeeRetryTemplate;

    @Override
    public List<Employee> getAllEmployees() {
        ServerResponse<List<Employee>> response = executeWithRetry(
                "getAllEmployees", () -> employeeRestClient.get().retrieve().body(EMPLOYEES_RESPONSE_TYPE));
        return Optional.ofNullable(response).map(ServerResponse::data).orElse(List.of());
    }

    @Override
    public Optional<Employee> getEmployeeById(String id) {
        try {
            ServerResponse<Employee> response = executeWithRetry(
                    "getEmployeeById",
                    () -> employeeRestClient.get().uri("/{id}", id).retrieve().body(EMPLOYEE_RESPONSE_TYPE));
            return Optional.ofNullable(response).map(ServerResponse::data);
        } catch (HttpClientErrorException.NotFound ignored) {
            return Optional.empty();
        }
    }

    @Override
    public Employee createEmployee(CreateEmployeeRequest request) {
        ServerResponse<Employee> response = executeWithRetry(
                "createEmployee",
                () -> employeeRestClient.post().body(request).retrieve().body(EMPLOYEE_RESPONSE_TYPE));
        Employee employee =
                Optional.ofNullable(response).map(ServerResponse::data).orElse(null);
        if (employee == null) {
            throw new DownstreamServiceException("Create employee call returned no employee.");
        }
        return employee;
    }

    @Override
    public boolean deleteEmployeeByName(String name) {
        ServerResponse<Boolean> response = executeWithRetry("deleteEmployeeByName", () -> employeeRestClient
                .method(HttpMethod.DELETE)
                .body(new DeleteEmployeeRequest(name))
                .retrieve()
                .body(DELETE_RESPONSE_TYPE));
        return Optional.ofNullable(response).map(ServerResponse::data).orElse(false);
    }

    private <T> T executeWithRetry(String operation, Supplier<T> supplier) {
        try {
            return employeeRetryTemplate.execute(retryContext -> supplier.get(), retryContext -> {
                Throwable lastThrowable = retryContext.getLastThrowable();
                if (lastThrowable instanceof RestClientException restClientException) {
                    throw restClientException;
                }
                throw new DownstreamServiceException(
                        "Failed to %s from mock employee API after retries.".formatted(operation), lastThrowable);
            });
        } catch (RestClientException ex) {
            throw new DownstreamServiceException("Failed to " + operation + " from mock employee API.", ex);
        }
    }
}
