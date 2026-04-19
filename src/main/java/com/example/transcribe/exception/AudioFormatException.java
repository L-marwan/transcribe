package com.example.transcribe.exception;

public class AudioFormatException extends RuntimeException {
    public AudioFormatException(String message) {
        super(message);
    }
    
    public AudioFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
