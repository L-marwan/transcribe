package com.example.transcribe.websocket;

import com.example.transcribe.service.TranscriptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.socket.BinaryMessage;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.vosk.Recognizer;

import java.nio.ByteBuffer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TranscriptionWebSocketHandlerTest {

    @Mock
    private TranscriptionService transcriptionService;

    @Mock
    private WebSocketSession session;

    @Mock
    private Recognizer recognizer;

    private TranscriptionWebSocketHandler handler;

    @BeforeEach
    void setUp() throws Exception {
        handler = new TranscriptionWebSocketHandler(transcriptionService);
        when(session.getId()).thenReturn("test-session");
        when(transcriptionService.createRecognizer()).thenReturn(recognizer);
    }

    @Test
    void shouldInitializeRecognizerOnConnectionEstablished() throws Exception {
        handler.afterConnectionEstablished(session);
        verify(transcriptionService).createRecognizer();
    }

    @Test
    void shouldSendPartialResultWhenAudioIsProcessed() throws Exception {
        handler.afterConnectionEstablished(session);
        
        byte[] audioData = new byte[]{1, 2, 3};
        BinaryMessage message = new BinaryMessage(audioData);
        
        when(recognizer.acceptWaveForm(any(byte[].class), anyInt())).thenReturn(false);
        when(recognizer.getPartialResult()).thenReturn("{\"partial\": \"hello\"}");
        
        handler.handleBinaryMessage(session, message);
        
        verify(session).sendMessage(new TextMessage("{\"partial\": \"hello\"}"));
    }

    @Test
    void shouldSendFullResultWhenPhraseIsComplete() throws Exception {
        handler.afterConnectionEstablished(session);
        
        byte[] audioData = new byte[]{1, 2, 3};
        BinaryMessage message = new BinaryMessage(audioData);
        
        when(recognizer.acceptWaveForm(any(byte[].class), anyInt())).thenReturn(true);
        when(recognizer.getResult()).thenReturn("{\"text\": \"hello world\"}");
        
        handler.handleBinaryMessage(session, message);
        
        verify(session).sendMessage(new TextMessage("{\"text\": \"hello world\"}"));
    }

    @Test
    void shouldSendFinalResultAndCloseOnConnectionClosed() throws Exception {
        handler.afterConnectionEstablished(session);
        
        when(session.isOpen()).thenReturn(true);
        when(recognizer.getFinalResult()).thenReturn("{\"text\": \"final result\"}");
        
        handler.afterConnectionClosed(session, CloseStatus.NORMAL);
        
        verify(session).sendMessage(new TextMessage("{\"text\": \"final result\"}"));
        verify(recognizer).close();
    }
}
