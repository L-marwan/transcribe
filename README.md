# ARD Voice-to-Text Microservice

Offline voice transcription REST API and Real-time Streaming service using Vosk and Spring Boot.

## Quick Start

1. **Download Vosk Model (High Accuracy)**
   
   The project now uses `vosk-model-en-us-0.22` (1.8GB) for better accuracy:
   - Word Error Rate: 5.69%
   - Much better transcription quality
   
   ```bash
   mkdir -p src/main/resources/models
   cd src/main/resources/models
   wget https://alphacephei.com/vosk/models/vosk-model-en-us-0.22.zip
   unzip vosk-model-en-us-0.22.zip
   rm vosk-model-en-us-0.22.zip
   ```

2. **Run Backend**
   ```bash
   mvnd clean spring-boot:run
   ```

3. **Run Frontend (Standalone)**
   ```bash
   cd frontend
   npm install
   npm run dev
   ```

## Features

### 1. REST API (File Upload)
Transcribe pre-recorded WAV files via standard HTTP POST.
```bash
curl -X POST http://localhost:8080/api/v1/transcribe -F "file=@sample.wav"
```

### 2. WebSocket Streaming (Real-time)
Stream live audio data from a microphone or stream and receive transcription results instantly.
- **Endpoint**: `ws://localhost:8080/ws/v1/transcribe`
- **Format**: Raw 16-bit PCM (16kHz, Mono)
- **Response**: JSON messages with `partial` (interim) or `text` (final) results.

### 3. Interactive Frontend
A decoupled React application (Vite + TypeScript + Tailwind) for testing real-time transcription.
- **Location**: `/frontend`
- **Features**: Live microphone capture, automatic resampling to 16kHz, and real-time transcript display.

## Audio Format Requirements

The application requires **PCM audio** (WAV for REST, raw PCM for WebSockets) with these specifications:
- **Format**: PCM 16-bit
- **Sample Rate**: 16,000 Hz (16 kHz) - STRICTLY ENFORCED
- **Channels**: Mono (single channel)

## API Endpoints

- `POST /api/v1/transcribe` - Upload audio file for transcription
  - Accepts: Multipart file
  - Returns: `{ "transcript": "..." }`
- `WS /ws/v1/transcribe` - WebSocket endpoint for streaming audio
  - Accepts: Binary PCM data
  - Returns: `{"partial": "..."}` or `{"text": "..."}`

## Model Configuration

### Default Model
Uses `vosk-model-en-us-0.22` (~1.8GB) for high accuracy. 16GB RAM is recommended.

### Small Model (Mobile/RPi)
If you need a lighter model:
```bash
wget https://alphacephei.com/vosk/models/vosk-model-small-en-us-0.15.zip
```
Update `application.properties`:
```properties
vosk.model.path=src/main/resources/models/vosk-model-small-en-us-0.15
```

## Testing

Tests require `-Dnet.bytebuddy.experimental=true` due to Java 25 compatibility:
```bash
mvnd test -Dnet.bytebuddy.experimental=true
```

## Requirements

- Java 21+
- Node.js & npm (for frontend)
- Maven Daemon (`mvnd`)
- RAM: 16GB+ recommended for high-accuracy model

## Project Structure

```
.
├── src/               # Backend Source
│   ├── main/
│   │   ├── java/      # Spring Boot application
│   │   └── resources/ # Config & Vosk Models
│   └── test/          # JUnit & Integration tests
├── frontend/          # React + Vite Application
└── pom.xml            # Maven Configuration
```

## License

MIT
