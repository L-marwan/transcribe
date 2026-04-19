package com.example.transcribe.service;

import com.example.transcribe.exception.AudioFormatException;
import com.example.transcribe.exception.TranscriptionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import org.vosk.Model;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TranscriptionServiceTest {
    
    @Mock
    private Model voskModel;
    
    private TranscriptionService transcriptionService;
    
    @BeforeEach
    void setUp() {
        transcriptionService = new TranscriptionService(voskModel);
    }
    
    @Test
    void shouldThrowExceptionWhenFileIsEmpty() {
        MultipartFile emptyFile = new MockMultipartFile(
            "file", "empty.wav", "audio/wav", new byte[0]
        );
        
        assertThrows(AudioFormatException.class, () -> 
            transcriptionService.transcribe(emptyFile)
        );
    }
}
