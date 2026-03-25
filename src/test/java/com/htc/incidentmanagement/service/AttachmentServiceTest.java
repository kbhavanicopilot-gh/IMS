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

import com.htc.incidentmanagement.model.Attachment;
import com.htc.incidentmanagement.repository.AttachmentRepository;
import com.htc.incidentmanagement.serviceImpl.AttachmentServiceImpl;

@ExtendWith(MockitoExtension.class)
@DisplayName("AttachmentService Unit Tests")
class AttachmentServiceTest {

    @Mock
    private AttachmentRepository attachmentRepository;

    @InjectMocks
    private AttachmentServiceImpl attachmentService;

    private Attachment testAttachment;

    @BeforeEach
    void setUp() {
        testAttachment = new Attachment();
        testAttachment.setId(1L);
        testAttachment.setFileName("document.pdf");
        testAttachment.setFilePath("/uploads/tickets/1/document.pdf");
        testAttachment.setFileSize(1024L);
    }

    @Test
    @DisplayName("Should get all attachments")
    void testGetAllAttachments() {
        // Arrange
        List<Attachment> attachments = Arrays.asList(testAttachment);
        when(attachmentRepository.findAll()).thenReturn(attachments);

        // Act
        List<Attachment> result = attachmentService.getAllAttachments();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("document.pdf", result.get(0).getFileName());
        verify(attachmentRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should get attachment by ID")
    void testGetAttachmentById() {
        // Arrange
        when(attachmentRepository.findById(1L)).thenReturn(Optional.of(testAttachment));

        // Act
        Attachment result = attachmentService.getAttachmentById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("document.pdf", result.getFileName());
        verify(attachmentRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when attachment not found")
    void testGetAttachmentByIdNotFound() {
        // Arrange
        when(attachmentRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(Exception.class, () -> attachmentService.getAttachmentById(999L));
        verify(attachmentRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should save attachment")
    void testSaveAttachment() {
        // Arrange
        when(attachmentRepository.save(any(Attachment.class))).thenReturn(testAttachment);

        // Act
        Attachment result = attachmentService.saveAttachment(testAttachment);

        // Assert
        assertNotNull(result);
        assertEquals("document.pdf", result.getFileName());
        verify(attachmentRepository, times(1)).save(any(Attachment.class));
    }

    @Test
    @DisplayName("Should delete attachment")
    void testDeleteAttachment() {
        // Arrange
        doNothing().when(attachmentRepository).deleteById(1L);

        // Act
        attachmentService.deleteAttachment(1L);

        // Assert
        verify(attachmentRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should get attachments by ticket ID")
    void testGetAttachmentsByTicketId() {
        // Arrange
        List<Attachment> attachments = Arrays.asList(testAttachment);
        when(attachmentRepository.findByTicketId(1L)).thenReturn(attachments);

        // Act
        List<Attachment> result = attachmentService.getAttachmentsByTicketId(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(attachmentRepository, times(1)).findByTicketId(1L);
    }
}
