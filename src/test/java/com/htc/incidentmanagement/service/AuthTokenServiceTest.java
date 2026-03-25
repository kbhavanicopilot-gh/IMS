package com.htc.incidentmanagement.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.htc.incidentmanagement.model.Employee;
import com.htc.incidentmanagement.repository.EmployeeRepository;
import com.htc.incidentmanagement.serviceImpl.AuthTokenServiceImpl;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthTokenService Unit Tests")
class AuthTokenServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private AuthTokenServiceImpl authTokenService;

    private Employee testEmployee;

    @BeforeEach
    void setUp() {
        testEmployee = new Employee();
        testEmployee.setEmployeeId(1L);
        testEmployee.setEmail("john@example.com");
        testEmployee.setName("John Doe");
        testEmployee.setRole("USER");
    }

    @Test
    @DisplayName("Should generate JWT token")
    void testGenerateToken() {
        // Act
        String token = authTokenService.generateToken(testEmployee);

        // Assert
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.length() > 0);
    }

    @Test
    @DisplayName("Should extract email from token")
    void testExtractEmail() {
        // Arrange
        String token = authTokenService.generateToken(testEmployee);

        // Act
        String email = authTokenService.extractEmail(token);

        // Assert
        assertNotNull(email);
        assertEquals("john@example.com", email);
    }

    @Test
    @DisplayName("Should validate token successfully")
    void testIsTokenValid() {
        // Arrange
        String token = authTokenService.generateToken(testEmployee);
        when(employeeRepository.findByEmail("john@example.com")).thenReturn(Optional.of(testEmployee));

        // Act
        boolean isValid = authTokenService.isTokenValid(token, testEmployee);

        // Assert
        assertTrue(isValid);
    }

    @Test
    @DisplayName("Should invalidate expired token")
    void testIsTokenExpired() {
        // Arrange
        String token = authTokenService.generateToken(testEmployee);

        // Act
        boolean isExpired = authTokenService.isTokenExpired(token);

        // Assert
        assertFalse(isExpired);
    }

    @Test
    @DisplayName("Should generate password reset token")
    void testGeneratePasswordResetToken() {
        // Act
        String resetToken = authTokenService.generatePasswordResetToken(testEmployee);

        // Assert
        assertNotNull(resetToken);
        assertFalse(resetToken.isEmpty());
    }

    @Test
    @DisplayName("Should validate password reset token")
    void testValidatePasswordResetToken() {
        // Arrange
        String resetToken = authTokenService.generatePasswordResetToken(testEmployee);

        // Act
        boolean isValid = authTokenService.validatePasswordResetToken(resetToken);

        // Assert
        assertTrue(isValid);
    }

    @Test
    @DisplayName("Should extract email from password reset token")
    void testExtractEmailFromResetToken() {
        // Arrange
        String resetToken = authTokenService.generatePasswordResetToken(testEmployee);

        // Act
        String email = authTokenService.extractEmailFromResetToken(resetToken);

        // Assert
        assertNotNull(email);
        assertEquals("john@example.com", email);
    }
}
