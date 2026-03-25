package com.htc.incidentmanagement.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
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

import com.htc.incidentmanagement.model.Employee;
import com.htc.incidentmanagement.repository.EmployeeRepository;
import com.htc.incidentmanagement.serviceImpl.EmployeeServiceImpl;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmployeeService Unit Tests")
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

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
    }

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
    @DisplayName("Should throw exception when employee not found by ID")
    void testGetEmployeeByIdNotFound() {
        // Arrange
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(Exception.class, () -> employeeService.getEmployeeById(999L));
        verify(employeeRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should create new employee")
    void testCreateEmployee() {
        // Arrange
        String rawPassword = "Password@123";
        String encodedPassword = "encodedPassword";
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(employeeRepository.save(any(Employee.class))).thenReturn(testEmployee);

        // Act
        Employee result = employeeService.createEmployee(testEmployee, rawPassword);

        // Assert
        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        verify(employeeRepository, times(1)).save(any(Employee.class));
        verify(passwordEncoder, times(1)).encode(rawPassword);
    }

    @Test
    @DisplayName("Should update employee")
    void testUpdateEmployee() {
        // Arrange
        Employee updatedEmployee = new Employee();
        updatedEmployee.setName("Jane Doe");
        updatedEmployee.setEmail("jane@example.com");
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
    @DisplayName("Should delete employee")
    void testDeleteEmployee() {
        // Arrange
        doNothing().when(employeeRepository).deleteById(1L);

        // Act
        employeeService.deleteEmployee(1L);

        // Assert
        verify(employeeRepository, times(1)).deleteById(1L);
    }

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

    @Test
    @DisplayName("Should check if employee exists by email")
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
    @DisplayName("Should update employee role")
    void testUpdateEmployeeRole() {
        // Arrange
        Employee updatedEmployee = new Employee();
        updatedEmployee.setRole("MANAGER");
        
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(testEmployee));
        when(employeeRepository.save(any(Employee.class))).thenReturn(updatedEmployee);

        // Act
        Employee result = employeeService.updateEmployeeRole(1L, "MANAGER");

        // Assert
        assertNotNull(result);
        verify(employeeRepository, times(1)).findById(1L);
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }
}
