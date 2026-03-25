package com.htc.incidentmanagement.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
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

import com.htc.incidentmanagement.model.Employee;
import com.htc.incidentmanagement.model.IncidentTicket;
import com.htc.incidentmanagement.model.TicketAssignment;
import com.htc.incidentmanagement.repository.TicketAssignmentRepository;
import com.htc.incidentmanagement.serviceImpl.TicketAssignmentServiceImpl;

@ExtendWith(MockitoExtension.class)
@DisplayName("TicketAssignmentService Unit Tests")
class TicketAssignmentServiceTest {

    @Mock
    private TicketAssignmentRepository assignmentRepository;

    @InjectMocks
    private TicketAssignmentServiceImpl assignmentService;

    private TicketAssignment testAssignment;
    private Employee testAgent;
    private IncidentTicket testTicket;

    @BeforeEach
    void setUp() {
        testAgent = new Employee();
        testAgent.setEmployeeId(1L);
        testAgent.setName("Agent Smith");
        testAgent.setRole("AGENT");

        testTicket = new IncidentTicket();
        testTicket.setId(1L);
        testTicket.setTitle("System Issue");
        testTicket.setStatus("OPEN");

        testAssignment = new TicketAssignment();
        testAssignment.setId(1L);
        testAssignment.setTicket(testTicket);
        testAssignment.setAssignedAgent(testAgent);
        testAssignment.setAssignedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("Should get all assignments")
    void testGetAllAssignments() {
        // Arrange
        List<TicketAssignment> assignments = Arrays.asList(testAssignment);
        when(assignmentRepository.findAll()).thenReturn(assignments);

        // Act
        List<TicketAssignment> result = assignmentService.getAllAssignments();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(assignmentRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should get assignment by ID")
    void testGetAssignmentById() {
        // Arrange
        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(testAssignment));

        // Act
        TicketAssignment result = assignmentService.getAssignmentById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Agent Smith", result.getAssignedAgent().getName());
        verify(assignmentRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when assignment not found")
    void testGetAssignmentByIdNotFound() {
        // Arrange
        when(assignmentRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(Exception.class, () -> assignmentService.getAssignmentById(999L));
        verify(assignmentRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should create new assignment")
    void testCreateAssignment() {
        // Arrange
        when(assignmentRepository.save(any(TicketAssignment.class))).thenReturn(testAssignment);

        // Act
        TicketAssignment result = assignmentService.createAssignment(testAssignment);

        // Assert
        assertNotNull(result);
        assertEquals("Agent Smith", result.getAssignedAgent().getName());
        verify(assignmentRepository, times(1)).save(any(TicketAssignment.class));
    }

    @Test
    @DisplayName("Should get assignments by ticket ID")
    void testGetAssignmentsByTicketId() {
        // Arrange
        List<TicketAssignment> assignments = Arrays.asList(testAssignment);
        when(assignmentRepository.findByTicketId(1L)).thenReturn(assignments);

        // Act
        List<TicketAssignment> result = assignmentService.getAssignmentsByTicketId(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(assignmentRepository, times(1)).findByTicketId(1L);
    }

    @Test
    @DisplayName("Should get assignments by agent ID")
    void testGetAssignmentsByAgentId() {
        // Arrange
        List<TicketAssignment> assignments = Arrays.asList(testAssignment);
        when(assignmentRepository.findByAssignedAgentId(1L)).thenReturn(assignments);

        // Act
        List<TicketAssignment> result = assignmentService.getAssignmentsByAgentId(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(assignmentRepository, times(1)).findByAssignedAgentId(1L);
    }

    @Test
    @DisplayName("Should delete assignment")
    void testDeleteAssignment() {
        // Arrange
        doNothing().when(assignmentRepository).deleteById(1L);

        // Act
        assignmentService.deleteAssignment(1L);

        // Assert
        verify(assignmentRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should update assignment")
    void testUpdateAssignment() {
        // Arrange
        Employee newAgent = new Employee();
        newAgent.setEmployeeId(2L);
        newAgent.setName("Agent Jones");

        TicketAssignment updatedAssignment = new TicketAssignment();
        updatedAssignment.setAssignedAgent(newAgent);
        
        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(testAssignment));
        when(assignmentRepository.save(any(TicketAssignment.class))).thenReturn(updatedAssignment);

        // Act
        TicketAssignment result = assignmentService.updateAssignment(1L, updatedAssignment);

        // Assert
        assertNotNull(result);
        verify(assignmentRepository, times(1)).findById(1L);
        verify(assignmentRepository, times(1)).save(any(TicketAssignment.class));
    }
}
