package com.reliaquest.api.service;

import com.reliaquest.api.client.EmployeeClient;
import com.reliaquest.api.exception.EmployeeDeletionException;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.model.CreateEmployeeRequest;
import com.reliaquest.api.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeClient employeeClient;

    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        employeeService = new EmployeeService(employeeClient);
    }

    @Test
    void getEmployeesByNameSearchShouldReturnMatchingEmployeesIgnoringCase() {
        List<Employee> employees = List.of(
                new Employee("1", "Alice Johnson", 100_000, 28, "Engineer", "alice@company.com"),
                new Employee("2", "Bob", 90_000, 30, "Engineer", "bob@company.com"),
                new Employee("3", "Alicia Keys", 110_000, 33, "Director", "alicia@company.com"),
                new Employee("4", "Ali", 120_000, 19, "Intern", "alisa@company.com"));
        when(employeeClient.getAllEmployees()).thenReturn(employees);

        List<Employee> result = employeeService.getEmployeesByNameSearch("ALI");

        assertThat(result).extracting(Employee::id).containsExactly("1", "3", "4");
    }

    @Test
    void getHighestSalaryOfEmployeesShouldReturnMaxSalary() {
        when(employeeClient.getAllEmployees())
                .thenReturn(List.of(
                        new Employee("1", "A", 100_000, 22, "Engineer", "a@company.com"),
                        new Employee("2", "B", 210_500, 31, "Lead", "b@company.com"),
                        new Employee("3", "C", 50_000, 27, "Analyst", "c@company.com")));

        int result = employeeService.getHighestSalaryOfEmployees();

        assertThat(result).isEqualTo(210_500);
    }

    @Test
    void getHighestSalaryOfEmployeesShouldReturnZeroForEmptyEmployees() {
        when(employeeClient.getAllEmployees()).thenReturn(List.of());

        int result = employeeService.getHighestSalaryOfEmployees();

        assertThat(result).isZero();
    }

    @Test
    void getTopTenHighestEarningEmployeeNamesShouldSortAndLimitResults() {
        List<Employee> employees = new ArrayList<>();
        IntStream.rangeClosed(1, 15)
                .forEach(i -> employees.add(new Employee(
                        Integer.toString(i), "Emp" + i, i * 10_000, 25, "Role", "emp" + i + "@company.com")));
        employees.sort(Comparator.comparing(Employee::salary));
        when(employeeClient.getAllEmployees()).thenReturn(employees);

        List<String> result = employeeService.getTopTenHighestEarningEmployeeNames();

        assertThat(result)
                .hasSize(10)
                .containsExactly("Emp15", "Emp14", "Emp13", "Emp12", "Emp11", "Emp10", "Emp9", "Emp8", "Emp7", "Emp6");
    }

    @Test
    void getEmployeeByIdShouldThrowWhenEmployeeDoesNotExist() {
        when(employeeClient.getEmployeeById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getEmployeeById("missing"))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    void createEmployeeShouldDelegateToClient() {
        CreateEmployeeRequest input = new CreateEmployeeRequest("Sam", 150_000, 30, "Architect");
        Employee created = new Employee("abc", "Sam", 150_000, 30, "Architect", "sam@company.com");
        when(employeeClient.createEmployee(input)).thenReturn(created);

        Employee result = employeeService.createEmployee(input);

        assertThat(result).isEqualTo(created);
    }

    @Test
    void deleteEmployeeByIdShouldDeleteUsingFoundEmployeeName() {
        Employee employee = new Employee("123", "Jane Doe", 125_000, 29, "Manager", "jane@company.com");
        when(employeeClient.getEmployeeById("123")).thenReturn(Optional.of(employee));
        when(employeeClient.deleteEmployeeByName("Jane Doe")).thenReturn(true);

        String result = employeeService.deleteEmployeeById("123");

        assertThat(result).isEqualTo("Jane Doe");
        verify(employeeClient).deleteEmployeeByName("Jane Doe");
    }

    @Test
    void deleteEmployeeByIdShouldThrowWhenDeleteFails() {
        Employee employee = new Employee("123", "Jane Doe", 125_000, 29, "Manager", "jane@company.com");
        when(employeeClient.getEmployeeById("123")).thenReturn(Optional.of(employee));
        when(employeeClient.deleteEmployeeByName(any())).thenReturn(false);

        assertThatThrownBy(() -> employeeService.deleteEmployeeById("123"))
                .isInstanceOf(EmployeeDeletionException.class);
    }
}
