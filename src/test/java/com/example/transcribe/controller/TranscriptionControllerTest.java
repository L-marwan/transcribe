package com.example.transcribe.controller;

import com.example.transcribe.dto.TranscriptionResponse;
import com.example.transcribe.service.TranscriptionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TranscriptionController.class)
class TranscriptionControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private TranscriptionService transcriptionService;
    
    @Test
    void shouldReturnTranscriptWhenValidAudioFile() throws Exception {
        var mockFile = new MockMultipartFile(
            "file", "test.wav", "audio/wav", "audio data".getBytes()
        );
        
        when(transcriptionService.transcribe(any()))
            .thenReturn("Hello world");
        
        mockMvc.perform(multipart("/api/v1/transcribe").file(mockFile))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.transcript").value("Hello world"));
    }
}
