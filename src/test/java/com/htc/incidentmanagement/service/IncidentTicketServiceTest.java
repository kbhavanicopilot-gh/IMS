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

import com.htc.incidentmanagement.model.IncidentTicket;
import com.htc.incidentmanagement.repository.IncidentTicketRepository;
import com.htc.incidentmanagement.serviceImpl.IncidentTicketServiceImpl;

@ExtendWith(MockitoExtension.class)
@DisplayName("IncidentTicketService Unit Tests")
class IncidentTicketServiceTest {

    @Mock
    private IncidentTicketRepository ticketRepository;

    @InjectMocks
    private IncidentTicketServiceImpl ticketService;

    private IncidentTicket testTicket;

    @BeforeEach
    void setUp() {
        testTicket = new IncidentTicket();
        testTicket.setId(1L);
        testTicket.setTitle("System Down");
        testTicket.setDescription("Production system is down");
        testTicket.setStatus("OPEN");
        testTicket.setPriority("CRITICAL");
        testTicket.setCreatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("Should return all tickets")
    void testGetAllTickets() {
        // Arrange
        List<IncidentTicket> tickets = Arrays.asList(testTicket);
        when(ticketRepository.findAll()).thenReturn(tickets);

        // Act
        List<IncidentTicket> result = ticketService.getAllTickets();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("System Down", result.get(0).getTitle());
        verify(ticketRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should get ticket by ID")
    void testGetTicketById() {
        // Arrange
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(testTicket));

        // Act
        IncidentTicket result = ticketService.getTicketById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("System Down", result.getTitle());
        verify(ticketRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when ticket not found")
    void testGetTicketByIdNotFound() {
        // Arrange
        when(ticketRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(Exception.class, () -> ticketService.getTicketById(999L));
        verify(ticketRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should create new ticket")
    void testCreateTicket() {
        // Arrange
        when(ticketRepository.save(any(IncidentTicket.class))).thenReturn(testTicket);

        // Act
        IncidentTicket result = ticketService.createTicket(testTicket);

        // Assert
        assertNotNull(result);
        assertEquals("System Down", result.getTitle());
        verify(ticketRepository, times(1)).save(any(IncidentTicket.class));
    }

    @Test
    @DisplayName("Should update ticket")
    void testUpdateTicket() {
        // Arrange
        IncidentTicket updatedTicket = new IncidentTicket();
        updatedTicket.setStatus("IN_PROGRESS");
        updatedTicket.setTitle("System Down - Being Fixed");
        
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(testTicket));
        when(ticketRepository.save(any(IncidentTicket.class))).thenReturn(updatedTicket);

        // Act
        IncidentTicket result = ticketService.updateTicket(1L, updatedTicket);

        // Assert
        assertNotNull(result);
        assertEquals("IN_PROGRESS", result.getStatus());
        verify(ticketRepository, times(1)).findById(1L);
        verify(ticketRepository, times(1)).save(any(IncidentTicket.class));
    }

    @Test
    @DisplayName("Should delete ticket")
    void testDeleteTicket() {
        // Arrange
        doNothing().when(ticketRepository).deleteById(1L);

        // Act
        ticketService.deleteTicket(1L);

        // Assert
        verify(ticketRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should get tickets by status")
    void testGetTicketsByStatus() {
        // Arrange
        List<IncidentTicket> openTickets = Arrays.asList(testTicket);
        when(ticketRepository.findByStatus("OPEN")).thenReturn(openTickets);

        // Act
        List<IncidentTicket> result = ticketService.getTicketsByStatus("OPEN");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("OPEN", result.get(0).getStatus());
        verify(ticketRepository, times(1)).findByStatus("OPEN");
    }

    @Test
    @DisplayName("Should get tickets by priority")
    void testGetTicketsByPriority() {
        // Arrange
        List<IncidentTicket> criticalTickets = Arrays.asList(testTicket);
        when(ticketRepository.findByPriority("CRITICAL")).thenReturn(criticalTickets);

        // Act
        List<IncidentTicket> result = ticketService.getTicketsByPriority("CRITICAL");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("CRITICAL", result.get(0).getPriority());
        verify(ticketRepository, times(1)).findByPriority("CRITICAL");
    }

    @Test
    @DisplayName("Should update ticket status")
    void testUpdateTicketStatus() {
        // Arrange
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(testTicket));
        when(ticketRepository.save(any(IncidentTicket.class))).thenReturn(testTicket);

        // Act
        IncidentTicket result = ticketService.updateTicketStatus(1L, "RESOLVED");

        // Assert
        assertNotNull(result);
        verify(ticketRepository, times(1)).findById(1L);
        verify(ticketRepository, times(1)).save(any(IncidentTicket.class));
    }
}
