package com.example.transcribe.controller;

import com.example.transcribe.dto.TranscriptionResponse;
import com.example.transcribe.service.TranscriptionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1")
public class TranscriptionController {
    private static final Logger log = LoggerFactory.getLogger(TranscriptionController.class);
    
    private final TranscriptionService transcriptionService;
    
    public TranscriptionController(TranscriptionService transcriptionService) {
        this.transcriptionService = transcriptionService;
    }
    
    @PostMapping("/transcribe")
    public ResponseEntity<TranscriptionResponse> transcribe(
            @RequestParam("file") MultipartFile audioFile) {
        log.info("Received transcription request for file: {} ({} bytes)", 
            audioFile.getOriginalFilename(), audioFile.getSize());
        
        var transcript = transcriptionService.transcribe(audioFile);
        var response = new TranscriptionResponse(transcript);
        
        return ResponseEntity.ok(response);
    }
}
