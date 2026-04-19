package com.example.transcribe.service;

import com.example.transcribe.exception.AudioFormatException;
import com.example.transcribe.exception.TranscriptionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.vosk.Model;
import org.vosk.Recognizer;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;

@Service
public class TranscriptionService {
    private static final Logger log = LoggerFactory.getLogger(TranscriptionService.class);
    public static final float SAMPLE_RATE = 16000f;
    private static final int BUFFER_SIZE = 4096;
    
    private final Model voskModel;
    
    public TranscriptionService(Model voskModel) {
        this.voskModel = voskModel;
    }

    public Recognizer createRecognizer() throws IOException {
        return new Recognizer(voskModel, SAMPLE_RATE);
    }
    
    public String transcribe(MultipartFile audioFile) {
        log.info("Starting transcription for file: {}", audioFile.getOriginalFilename());
        
        if (audioFile.isEmpty()) {
            throw new AudioFormatException("Audio file is empty");
        }
        
        try (var inputStream = audioFile.getInputStream()) {
            return processAudioStream(inputStream);
        } catch (IOException e) {
            log.error("Failed to read audio file", e);
            throw new TranscriptionException("Failed to read audio file", e);
        }
    }
    
    private String processAudioStream(InputStream inputStream) {
        var transcriptBuilder = new StringBuilder();
        
        try (var recognizer = new Recognizer(voskModel, SAMPLE_RATE);
             var audioInputStream = AudioSystem.getAudioInputStream(new BufferedInputStream(inputStream))) {
            validateAudioFormat(audioInputStream);
            
            var buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            
            while ((bytesRead = audioInputStream.read(buffer)) >= 0) {
                if (recognizer.acceptWaveForm(buffer, bytesRead)) {
                    var result = recognizer.getResult();
                    appendTranscript(transcriptBuilder, result);
                }
            }
            
            var finalResult = recognizer.getFinalResult();
            log.debug("Final result: {}", finalResult);
            appendTranscript(transcriptBuilder, finalResult);
            
            var transcript = transcriptBuilder.toString().trim();
            log.info("Transcription completed. Transcript: '{}', Length: {} characters", transcript, transcript.length());
            
            return transcript;
            
        } catch (UnsupportedAudioFileException e) {
            log.error("Unsupported audio format", e);
            throw new AudioFormatException("Unsupported audio format. Please use PCM 16-bit 16kHz mono WAV", e);
        } catch (IOException e) {
            log.error("Failed to process audio stream", e);
            throw new TranscriptionException("Failed to process audio", e);
        }
    }
    
    private void validateAudioFormat(AudioInputStream audioInputStream) {
        var format = audioInputStream.getFormat();
        log.debug("Audio format - Sample rate: {}, Channels: {}, Sample size: {}",
            format.getSampleRate(), format.getChannels(), format.getSampleSizeInBits());
        
        if (format.getSampleRate() != SAMPLE_RATE) {
            throw new AudioFormatException(
                "Audio sample rate must be " + SAMPLE_RATE + " Hz, got " + format.getSampleRate()
            );
        }
    }
    
    private void appendTranscript(StringBuilder builder, String result) {
        if (result != null && !result.isEmpty()) {
            var text = extractText(result);
            if (!text.isEmpty()) {
                if (builder.length() > 0) {
                    builder.append(" ");
                }
                builder.append(text);
            }
        }
    }
    
    private String extractText(String jsonResult) {
        log.debug("Raw Vosk result: {}", jsonResult);
        try {
            // Handle both formats: "text":"..." and "text" : "..."
            var textKeyIndex = jsonResult.indexOf("\"text\"");
            if (textKeyIndex >= 0) {
                var colonIndex = jsonResult.indexOf(':', textKeyIndex);
                if (colonIndex > 0) {
                    var quoteStart = jsonResult.indexOf('"', colonIndex);
                    if (quoteStart > 0) {
                        var quoteEnd = jsonResult.indexOf('"', quoteStart + 1);
                        if (quoteEnd > quoteStart) {
                            var text = jsonResult.substring(quoteStart + 1, quoteEnd);
                            log.debug("Extracted text: '{}'", text);
                            return text;
                        }
                    }
                }
            }
            log.debug("No text found in result: {}", jsonResult);
        } catch (Exception e) {
            log.warn("Failed to parse Vosk result: {}", jsonResult, e);
        }
        return "";
    }
}
