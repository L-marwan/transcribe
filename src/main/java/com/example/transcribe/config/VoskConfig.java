package com.example.transcribe.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.vosk.Model;
import java.io.File;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Configuration class for setting up the Vosk speech recognition model.
 * This class handles the initialization and loading of the Vosk model used for
 * offline voice-to-text transcription.
 */
@Configuration
public class VoskConfig {
    private static final Logger log = LoggerFactory.getLogger(VoskConfig.class);
    
    /**
     * The path to the Vosk model directory. This is injected from application properties.
     */
    @Value("${vosk.model.path}")
    private String modelPath;
    
    /**
     * Creates and configures the Vosk Model bean for speech recognition.
     * This method loads the Vosk model from the specified path and performs validation
     * to ensure the model exists and can be loaded successfully.
     *
     * @return A configured Vosk Model instance ready for speech recognition
     * @throws IllegalStateException if the model directory doesn't exist or cannot be loaded
     */
    @Bean
    public Model voskModel() {
        log.info("Loading Vosk model from: {}", modelPath);
        var modelDir = new File(modelPath);
        
        if (!modelDir.exists()) {
            throw new IllegalStateException(
                "Vosk model not found at: " + modelPath + 
                ". Please download from https://alphacephei.com/vosk/models"
            );
        }
        
        try {
            var model = new Model(modelPath);
            log.info("Vosk model loaded successfully");
            return model;
        } catch (IOException e) {
            log.error("Failed to load Vosk model", e);
            throw new IllegalStateException("Failed to load Vosk model from: " + modelPath, e);
        }
    }
}
