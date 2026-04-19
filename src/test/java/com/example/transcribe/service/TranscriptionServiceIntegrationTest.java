package com.example.transcribe.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "VOSK_MODEL_PATH", matches = ".+")
class TranscriptionServiceIntegrationTest {

    @Autowired
    private TranscriptionService transcriptionService;

    @Test
    void shouldTranscribeAudioFileWithSpeech() throws IOException {
        // Load the test audio file from resources
        ClassPathResource resource = new ClassPathResource("test.wav");
        byte[] audioBytes = Files.readAllBytes(Path.of(resource.getURI()));

        MultipartFile audioFile = new MockMultipartFile(
            "file",
            "test.wav",
            "audio/wav",
            audioBytes
        );

        // Perform transcription
        String transcript = transcriptionService.transcribe(audioFile);

        // Assert that the transcription is not empty and contains actual text
        assertNotNull(transcript, "Transcript should not be null");
        assertFalse(transcript.isEmpty(), "Transcript should not be empty - the audio file contains speech");
        System.out.println("Transcription result: " + transcript);
    }
}
