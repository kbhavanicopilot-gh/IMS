package com.htc.incidentmanagement.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.htc.incidentmanagement.dto.CreateEmployeeRequest;
import com.htc.incidentmanagement.dto.EmployeeListResponse;
import com.htc.incidentmanagement.dto.EmployeeSummary;
import com.htc.incidentmanagement.model.Employee;
import com.htc.incidentmanagement.service.EmployeeService;

import jakarta.servlet.http.HttpSession;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmployeeController Unit Tests")
class EmployeeControllerTest {

    @Mock
    private EmployeeService employeeService;

    @Mock
    private HttpSession session;

    @InjectMocks
    private EmployeeController employeeController;

    private Employee testEmployee;
    private CreateEmployeeRequest createRequest;

    @BeforeEach
    void setUp() {
        testEmployee = new Employee();
        testEmployee.setEmployeeId(1L);
        testEmployee.setName("John Doe");
        testEmployee.setEmail("john@example.com");
        testEmployee.setRole("USER");

        createRequest = new CreateEmployeeRequest();
        createRequest.setName("John Doe");
        createRequest.setEmail("john@example.com");
        createRequest.setRole("USER");
        createRequest.setPassword("Password@123");
    }

    @Test
    @DisplayName("Should return all employees")
    void testGetAllEmployees() {
        // Arrange
        List<Employee> employees = Arrays.asList(testEmployee);
        when(employeeService.getAllEmployees()).thenReturn(employees);

        // Act
        ResponseEntity<EmployeeListResponse> response = employeeController.getAllEmployees(null, session);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getTotalCount());
        verify(employeeService, times(1)).getAllEmployees();
    }

    @Test
    @DisplayName("Should return employees filtered by role")
    void testGetAllEmployeesByRole() {
        // Arrange
        List<Employee> employees = Arrays.asList(testEmployee);
        when(employeeService.getEmployeesByRole("USER")).thenReturn(employees);

        // Act
        ResponseEntity<EmployeeListResponse> response = employeeController.getAllEmployees("USER", session);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getTotalCount());
        verify(employeeService, times(1)).getEmployeesByRole("USER");
    }

    @Test
    @DisplayName("Should create employee successfully")
    void testCreateEmployee() {
        // Arrange
        when(employeeService.createEmployee(any(Employee.class), eq("Password@123")))
                .thenReturn(testEmployee);

        // Act
        ResponseEntity<EmployeeSummary> response = employeeController.createEmployee(createRequest, session);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("John Doe", response.getBody().getName());
        assertEquals("john@example.com", response.getBody().getEmail());
        verify(employeeService, times(1)).createEmployee(any(Employee.class), eq("Password@123"));
    }

    @Test
    @DisplayName("Should get employee by ID")
    void testGetEmployeeById() {
        // Arrange
        when(employeeService.getEmployeeById(1L)).thenReturn(testEmployee);

        // Act
        ResponseEntity<EmployeeSummary> response = employeeController.getEmployeeById(1L);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getEmployeeId());
        assertEquals("John Doe", response.getBody().getName());
        verify(employeeService, times(1)).getEmployeeById(1L);
    }

    @Test
    @DisplayName("Should update employee successfully")
    void testUpdateEmployee() {
        // Arrange
        Employee updatedEmployee = new Employee();
        updatedEmployee.setEmployeeId(1L);
        updatedEmployee.setName("Jane Doe");
        updatedEmployee.setEmail("jane@example.com");
        updatedEmployee.setRole("ADMIN");

        when(employeeService.getEmployeeById(1L)).thenReturn(testEmployee);
        when(employeeService.updateEmployee(eq(1L), any(Employee.class))).thenReturn(updatedEmployee);

        CreateEmployeeRequest updateRequest = new CreateEmployeeRequest();
        updateRequest.setName("Jane Doe");
        updateRequest.setEmail("jane@example.com");
        updateRequest.setRole("ADMIN");

        // Act
        ResponseEntity<EmployeeSummary> response = employeeController.updateEmployee(1L, updateRequest, session);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Jane Doe", response.getBody().getName());
        verify(employeeService, times(1)).getEmployeeById(1L);
        verify(employeeService, times(1)).updateEmployee(eq(1L), any(Employee.class));
    }

    @Test
    @DisplayName("Should delete employee successfully")
    void testDeleteEmployee() {
        // Arrange
        doNothing().when(employeeService).deleteEmployee(1L);

        // Act
        ResponseEntity<Void> response = employeeController.deleteEmployee(1L, session);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(employeeService, times(1)).deleteEmployee(1L);
    }

    @Test
    @DisplayName("Should update employee role successfully")
    void testUpdateEmployeeRole() {
        // Arrange
        Employee updatedEmployee = new Employee();
        updatedEmployee.setEmployeeId(1L);
        updatedEmployee.setName("John Doe");
        updatedEmployee.setEmail("john@example.com");
        updatedEmployee.setRole("ADMIN");

        when(employeeService.updateEmployeeRole(1L, "ADMIN")).thenReturn(updatedEmployee);

        // Act
        ResponseEntity<EmployeeSummary> response = employeeController.updateRole(1L, "ADMIN", session);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("ADMIN", response.getBody().getRole());
        verify(employeeService, times(1)).updateEmployeeRole(1L, "ADMIN");
    }

    @Test
    @DisplayName("Should throw exception when creating employee with service error")
    void testCreateEmployeeServiceThrows() {
        // Arrange
        when(employeeService.createEmployee(any(Employee.class), eq("Password@123")))
                .thenThrow(new RuntimeException("Email already exists"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> employeeController.createEmployee(createRequest, session));
        verify(employeeService, times(1)).createEmployee(any(Employee.class), eq("Password@123"));
    }

    @Test
    @DisplayName("Should throw exception when employee not found by ID")
    void testGetEmployeeByIdNotFound() {
        // Arrange
        when(employeeService.getEmployeeById(999L)).thenThrow(new RuntimeException("Employee not found"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> employeeController.getEmployeeById(999L));
        verify(employeeService, times(1)).getEmployeeById(999L);
    }

    @Test
    @DisplayName("Should throw exception when deleting employee with assigned tickets")
    void testDeleteEmployeeWithAssignedTickets() {
        // Arrange
        doThrow(new RuntimeException("Cannot delete employee with assigned tickets"))
                .when(employeeService).deleteEmployee(1L);

        // Act & Assert
        assertThrows(RuntimeException.class, () -> employeeController.deleteEmployee(1L, session));
        verify(employeeService, times(1)).deleteEmployee(1L);
    }
}
