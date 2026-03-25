package com.htc.incidentmanagement.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.htc.incidentmanagement.exception.BusinessValidationException;
import com.htc.incidentmanagement.exception.DuplicateResourceException;
import com.htc.incidentmanagement.exception.ResourceNotFoundException;
import com.htc.incidentmanagement.model.Employee;
import com.htc.incidentmanagement.model.IncidentTicket;
import com.htc.incidentmanagement.repository.EmployeeAuthRepository;
import com.htc.incidentmanagement.repository.EmployeeRepository;
import com.htc.incidentmanagement.serviceImpl.EmployeeServiceImpl;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmployeeService Unit Tests")
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeAuthRepository employeeAuthRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee testEmployee;

    @BeforeEach
    void setUp() {
        testEmployee = new Employee();
        testEmployee.setEmployeeId(1L);
        testEmployee.setName("John Doe");
        testEmployee.setEmail("john@example.com");
        testEmployee.setRole("USER");
        testEmployee.setAssignedTickets(Collections.emptyList());
    }

    // ----------------------- getAllEmployees -----------------------

    @Test
    @DisplayName("Should return all employees")
    void testGetAllEmployees() {
        // Arrange
        List<Employee> expectedEmployees = Arrays.asList(testEmployee);
        when(employeeRepository.findAll()).thenReturn(expectedEmployees);

        // Act
        List<Employee> result = employeeService.getAllEmployees();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getName());
        verify(employeeRepository, times(1)).findAll();
    }

    // ----------------------- getEmployeeById -----------------------

    @Test
    @DisplayName("Should get employee by ID")
    void testGetEmployeeById() {
        // Arrange
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(testEmployee));

        // Act
        Employee result = employeeService.getEmployeeById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getEmployeeId());
        assertEquals("John Doe", result.getName());
        verify(employeeRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when employee not found by ID")
    void testGetEmployeeByIdNotFound() {
        // Arrange
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> employeeService.getEmployeeById(999L));
        verify(employeeRepository, times(1)).findById(999L);
    }

    // ----------------------- createEmployee -----------------------

    @Test
    @DisplayName("Should create new employee")
    void testCreateEmployee() {
        // Arrange
        String rawPassword = "Password@123";
        String encodedPassword = "encodedPassword";
        when(employeeRepository.existsByEmail(testEmployee.getEmail())).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenReturn(testEmployee);
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);

        // Act
        Employee result = employeeService.createEmployee(testEmployee, rawPassword);

        // Assert
        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        verify(employeeRepository, times(1)).existsByEmail(testEmployee.getEmail());
        verify(employeeRepository, times(1)).save(any(Employee.class));
        verify(employeeAuthRepository, times(1)).save(any());
        verify(passwordEncoder, times(1)).encode(rawPassword);
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when creating employee with duplicate email")
    void testCreateEmployee_duplicateEmail() {
        // Arrange
        when(employeeRepository.existsByEmail(testEmployee.getEmail())).thenReturn(true);

        // Act & Assert
        assertThrows(DuplicateResourceException.class,
                () -> employeeService.createEmployee(testEmployee, "Password@123"));
        verify(employeeRepository, never()).save(any());
        verify(employeeAuthRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw BusinessValidationException when creating employee with empty name")
    void testCreateEmployee_emptyName() {
        // Arrange
        testEmployee.setName("  ");

        // Act & Assert
        assertThrows(BusinessValidationException.class,
                () -> employeeService.createEmployee(testEmployee, "Password@123"));
        verify(employeeRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw BusinessValidationException when creating employee with invalid email")
    void testCreateEmployee_invalidEmail() {
        // Arrange
        testEmployee.setEmail("not-an-email");

        // Act & Assert
        assertThrows(BusinessValidationException.class,
                () -> employeeService.createEmployee(testEmployee, "Password@123"));
        verify(employeeRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw BusinessValidationException when creating employee with invalid role")
    void testCreateEmployee_invalidRole() {
        // Arrange
        testEmployee.setRole("UNKNOWN_ROLE");

        // Act & Assert
        assertThrows(BusinessValidationException.class,
                () -> employeeService.createEmployee(testEmployee, "Password@123"));
        verify(employeeRepository, never()).save(any());
    }

    // ----------------------- updateEmployee -----------------------

    @Test
    @DisplayName("Should update employee")
    void testUpdateEmployee() {
        // Arrange
        Employee updatedEmployee = new Employee();
        updatedEmployee.setName("Jane Doe");
        updatedEmployee.setEmail("john@example.com"); // same email – no duplicate check needed
        updatedEmployee.setRole("ADMIN");

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(testEmployee));
        when(employeeRepository.save(any(Employee.class))).thenReturn(updatedEmployee);

        // Act
        Employee result = employeeService.updateEmployee(1L, updatedEmployee);

        // Assert
        assertNotNull(result);
        assertEquals("Jane Doe", result.getName());
        verify(employeeRepository, times(1)).findById(1L);
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating non-existent employee")
    void testUpdateEmployee_notFound() {
        // Arrange
        Employee updatedEmployee = new Employee();
        updatedEmployee.setName("Jane Doe");
        updatedEmployee.setEmail("jane@example.com");
        updatedEmployee.setRole("ADMIN");

        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class,
                () -> employeeService.updateEmployee(99L, updatedEmployee));
        verify(employeeRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when updating employee email to an existing one")
    void testUpdateEmployee_duplicateEmail() {
        // Arrange
        Employee updatedEmployee = new Employee();
        updatedEmployee.setName("Jane Doe");
        updatedEmployee.setEmail("other@example.com");
        updatedEmployee.setRole("ADMIN");

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(testEmployee));
        when(employeeRepository.existsByEmail("other@example.com")).thenReturn(true);

        // Act & Assert
        assertThrows(DuplicateResourceException.class,
                () -> employeeService.updateEmployee(1L, updatedEmployee));
        verify(employeeRepository, never()).save(any());
    }

    // ----------------------- deleteEmployee -----------------------

    @Test
    @DisplayName("Should delete employee with no assigned tickets")
    void testDeleteEmployee() {
        // Arrange
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(testEmployee));

        // Act
        employeeService.deleteEmployee(1L);

        // Assert
        verify(employeeRepository, times(1)).findById(1L);
        verify(employeeRepository, times(1)).delete(testEmployee);
    }

    @Test
    @DisplayName("Should throw BusinessValidationException when deleting employee with assigned tickets")
    void testDeleteEmployee_withAssignedTickets() {
        // Arrange
        IncidentTicket ticket = new IncidentTicket();
        testEmployee.setAssignedTickets(List.of(ticket));
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(testEmployee));

        // Act & Assert
        assertThrows(BusinessValidationException.class,
                () -> employeeService.deleteEmployee(1L));
        verify(employeeRepository, never()).delete(any());
    }

    // ----------------------- getEmployeesByRole -----------------------

    @Test
    @DisplayName("Should get employees by role")
    void testGetEmployeesByRole() {
        // Arrange
        List<Employee> admins = Arrays.asList(testEmployee);
        when(employeeRepository.findByRole("ADMIN")).thenReturn(admins);

        // Act
        List<Employee> result = employeeService.getEmployeesByRole("ADMIN");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(employeeRepository, times(1)).findByRole("ADMIN");
    }

    // ----------------------- existsByEmail -----------------------

    @Test
    @DisplayName("Should return true when employee exists by email")
    void testExistsByEmail() {
        // Arrange
        when(employeeRepository.existsByEmail("john@example.com")).thenReturn(true);

        // Act
        boolean result = employeeService.existsByEmail("john@example.com");

        // Assert
        assertTrue(result);
        verify(employeeRepository, times(1)).existsByEmail("john@example.com");
    }

    @Test
    @DisplayName("Should return false when employee does not exist by email")
    void testExistsByEmail_notFound() {
        // Arrange
        when(employeeRepository.existsByEmail("unknown@example.com")).thenReturn(false);

        // Act
        boolean result = employeeService.existsByEmail("unknown@example.com");

        // Assert
        assertFalse(result);
        verify(employeeRepository, times(1)).existsByEmail("unknown@example.com");
    }

    // ----------------------- updateEmployeeRole -----------------------

    @Test
    @DisplayName("Should update employee role")
    void testUpdateEmployeeRole() {
        // Arrange
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(testEmployee));
        when(employeeRepository.save(any(Employee.class))).thenReturn(testEmployee);

        // Act
        Employee result = employeeService.updateEmployeeRole(1L, "MANAGER");

        // Assert
        assertNotNull(result);
        verify(employeeRepository, times(1)).findById(1L);
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating role of non-existent employee")
    void testUpdateEmployeeRole_notFound() {
        // Arrange
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class,
                () -> employeeService.updateEmployeeRole(99L, "ADMIN"));
        verify(employeeRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw BusinessValidationException when updating employee role to an invalid value")
    void testUpdateEmployeeRole_invalidRole() {
        // Arrange
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(testEmployee));

        // Act & Assert
        assertThrows(BusinessValidationException.class,
                () -> employeeService.updateEmployeeRole(1L, "INVALID_ROLE"));
        verify(employeeRepository, never()).save(any());
    }
}
