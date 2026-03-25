package com.htc.incidentmanagement.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.htc.incidentmanagement.dto.LoginRequest;
import com.htc.incidentmanagement.dto.LoginResponse;
import com.htc.incidentmanagement.model.Employee;
import com.htc.incidentmanagement.repository.EmployeeRepository;
import com.htc.incidentmanagement.serviceImpl.AuthServiceImpl;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Unit Tests")
class AuthServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthTokenService authTokenService;

    @InjectMocks
    private AuthServiceImpl authService;

    private Employee testEmployee;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        testEmployee = new Employee();
        testEmployee.setEmployeeId(1L);
        testEmployee.setEmail("john@example.com");
        testEmployee.setName("John Doe");
        testEmployee.setPassword("encodedPassword");
        testEmployee.setRole("USER");

        loginRequest = new LoginRequest();
        loginRequest.setEmail("john@example.com");
        loginRequest.setPassword("Password@123");
    }

    @Test
    @DisplayName("Should login successfully with valid credentials")
    void testLoginSuccess() {
        // Arrange
        when(employeeRepository.findByEmail("john@example.com")).thenReturn(Optional.of(testEmployee));
        when(passwordEncoder.matches("Password@123", testEmployee.getPassword())).thenReturn(true);
        when(authTokenService.generateToken(testEmployee)).thenReturn("jwtToken123");

        // Act
        LoginResponse result = authService.login(loginRequest);

        // Assert
        assertNotNull(result);
        assertEquals("jwtToken123", result.getToken());
        verify(employeeRepository, times(1)).findByEmail("john@example.com");
        verify(passwordEncoder, times(1)).matches("Password@123", testEmployee.getPassword());
        verify(authTokenService, times(1)).generateToken(testEmployee);
    }

    @Test
    @DisplayName("Should fail login with invalid email")
    void testLoginInvalidEmail() {
        // Arrange
        when(employeeRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(Exception.class, () -> authService.login(loginRequest));
        verify(employeeRepository, times(1)).findByEmail("john@example.com");
    }

    @Test
    @DisplayName("Should fail login with invalid password")
    void testLoginInvalidPassword() {
        // Arrange
        when(employeeRepository.findByEmail("john@example.com")).thenReturn(Optional.of(testEmployee));
        when(passwordEncoder.matches("WrongPassword", testEmployee.getPassword())).thenReturn(false);

        // Act & Assert
        LoginRequest invalidRequest = new LoginRequest();
        invalidRequest.setEmail("john@example.com");
        invalidRequest.setPassword("WrongPassword");
        
        assertThrows(Exception.class, () -> authService.login(invalidRequest));
        verify(employeeRepository, times(1)).findByEmail("john@example.com");
        verify(passwordEncoder, times(1)).matches("WrongPassword", testEmployee.getPassword());
    }

    @Test
    @DisplayName("Should set or update password")
    void testSetOrUpdatePassword() {
        // Arrange
        String newPassword = "NewPassword@123";
        String encodedPassword = "newEncodedPassword";
        
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(testEmployee));
        when(passwordEncoder.encode(newPassword)).thenReturn(encodedPassword);
        when(employeeRepository.save(any(Employee.class))).thenReturn(testEmployee);

        // Act
        authService.setOrUpdatePassword(1L, newPassword);

        // Assert
        verify(employeeRepository, times(1)).findById(1L);
        verify(passwordEncoder, times(1)).encode(newPassword);
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    @DisplayName("Should initiate forgot password")
    void testInitiateForgotPassword() {
        // Arrange
        when(employeeRepository.findByEmail("john@example.com")).thenReturn(Optional.of(testEmployee));
        doNothing().when(authTokenService).generatePasswordResetToken(testEmployee);

        // Act
        authService.initiateForgotPassword("john@example.com");

        // Assert
        verify(employeeRepository, times(1)).findByEmail("john@example.com");
        verify(authTokenService, times(1)).generatePasswordResetToken(testEmployee);
    }

    @Test
    @DisplayName("Should throw exception for non-existent email in forgot password")
    void testInitiateForgotPasswordEmailNotFound() {
        // Arrange
        when(employeeRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(Exception.class, () -> authService.initiateForgotPassword("nonexistent@example.com"));
        verify(employeeRepository, times(1)).findByEmail("nonexistent@example.com");
    }
}
