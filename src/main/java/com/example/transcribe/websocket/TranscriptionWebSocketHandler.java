package com.example.transcribe.websocket;

import com.example.transcribe.service.TranscriptionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.BinaryMessage;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.BinaryWebSocketHandler;
import org.vosk.Recognizer;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TranscriptionWebSocketHandler extends BinaryWebSocketHandler {
    private static final Logger log = LoggerFactory.getLogger(TranscriptionWebSocketHandler.class);
    
    private final TranscriptionService transcriptionService;
    private final Map<String, Recognizer> recognizers = new ConcurrentHashMap<>();

    public TranscriptionWebSocketHandler(TranscriptionService transcriptionService) {
        this.transcriptionService = transcriptionService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        log.info("WebSocket connection established: {}", session.getId());
        try {
            Recognizer recognizer = transcriptionService.createRecognizer();
            recognizers.put(session.getId(), recognizer);
        } catch (Exception e) {
            log.error("Failed to create recognizer for session: {}", session.getId(), e);
            try {
                session.close(CloseStatus.SERVER_ERROR);
            } catch (IOException ioe) {
                log.error("Failed to close session after error", ioe);
            }
        }
    }

    @Override
    protected void handleBinaryMessage(WebSocketSession session, BinaryMessage message) throws IOException {
        Recognizer recognizer = recognizers.get(session.getId());
        if (recognizer == null) {
            log.warn("No recognizer found for session: {}", session.getId());
            return;
        }

        java.nio.ByteBuffer payloadBuffer = message.getPayload();
        byte[] payload = new byte[payloadBuffer.remaining()];
        payloadBuffer.get(payload);

        if (recognizer.acceptWaveForm(payload, payload.length)) {
            String result = recognizer.getResult();
            session.sendMessage(new TextMessage(result));
        } else {
            String partialResult = recognizer.getPartialResult();
            session.sendMessage(new TextMessage(partialResult));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws IOException {
        log.info("WebSocket connection closed: {} (status: {})", session.getId(), status);
        Recognizer recognizer = recognizers.remove(session.getId());
        if (recognizer != null) {
            try {
                String finalResult = recognizer.getFinalResult();
                if (session.isOpen()) {
                    session.sendMessage(new TextMessage(finalResult));
                }
            } finally {
                recognizer.close();
            }
        }
    }
    
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("WebSocket transport error for session: {}", session.getId(), exception);
        session.close(CloseStatus.SERVER_ERROR);
    }
}
