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

import com.htc.incidentmanagement.model.SLA;
import com.htc.incidentmanagement.repository.SLARepository;
import com.htc.incidentmanagement.serviceImpl.SLAServiceImpl;

@ExtendWith(MockitoExtension.class)
@DisplayName("SLAService Unit Tests")
class SLAServiceTest {

    @Mock
    private SLARepository slaRepository;

    @InjectMocks
    private SLAServiceImpl slaService;

    private SLA testSLA;

    @BeforeEach
    void setUp() {
        testSLA = new SLA();
        testSLA.setId(1L);
        testSLA.setName("Critical SLA");
        testSLA.setDescription("For critical issues");
        testSLA.setResolutionTimeInHours(4);
    }

    @Test
    @DisplayName("Should return all SLAs")
    void testGetAllSLAs() {
        // Arrange
        List<SLA> slas = Arrays.asList(testSLA);
        when(slaRepository.findAll()).thenReturn(slas);

        // Act
        List<SLA> result = slaService.getAllSLAs();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Critical SLA", result.get(0).getName());
        verify(slaRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should get SLA by ID")
    void testGetSLAById() {
        // Arrange
        when(slaRepository.findById(1L)).thenReturn(Optional.of(testSLA));

        // Act
        SLA result = slaService.getSLAById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Critical SLA", result.getName());
        verify(slaRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when SLA not found")
    void testGetSLAByIdNotFound() {
        // Arrange
        when(slaRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(Exception.class, () -> slaService.getSLAById(999L));
        verify(slaRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should create new SLA")
    void testCreateSLA() {
        // Arrange
        when(slaRepository.save(any(SLA.class))).thenReturn(testSLA);

        // Act
        SLA result = slaService.createSLA(testSLA);

        // Assert
        assertNotNull(result);
        assertEquals("Critical SLA", result.getName());
        verify(slaRepository, times(1)).save(any(SLA.class));
    }

    @Test
    @DisplayName("Should update SLA")
    void testUpdateSLA() {
        // Arrange
        SLA updatedSLA = new SLA();
        updatedSLA.setName("High Priority SLA");
        updatedSLA.setResolutionTimeInHours(8);
        
        when(slaRepository.findById(1L)).thenReturn(Optional.of(testSLA));
        when(slaRepository.save(any(SLA.class))).thenReturn(updatedSLA);

        // Act
        SLA result = slaService.updateSLA(1L, updatedSLA);

        // Assert
        assertNotNull(result);
        assertEquals("High Priority SLA", result.getName());
        verify(slaRepository, times(1)).findById(1L);
        verify(slaRepository, times(1)).save(any(SLA.class));
    }

    @Test
    @DisplayName("Should delete SLA")
    void testDeleteSLA() {
        // Arrange
        doNothing().when(slaRepository).deleteById(1L);

        // Act
        slaService.deleteSLA(1L);

        // Assert
        verify(slaRepository, times(1)).deleteById(1L);
    }
}
