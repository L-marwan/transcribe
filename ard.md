# ARD: Offline Voice-to-Text Microservice (Java/Spring)

## 1. Project Overview
- **Goal**: Create a Spring Boot REST API that accepts an audio file and returns a plaintext transcription.
- **Engine**: Vosk (Offline Speech Recognition).
- **Target**: High-performance, local-only processing.

## 2. Technical Stack
- **Runtime**: Java 21+
- **Framework**: Spring Boot 3.x (Web, DevTools)
- **Library**: `com.alphacephei:vosk:0.3.45`
- **Build Tool**: Maven

## 3. Implementation Details

### A. Dependencies (pom.xml)
Include the standard Spring Boot Web starter and the Vosk native library:
- `spring-boot-starter-web`
- `com.alphacephei:vosk` (Check for latest version)

### B. Functional Requirements
- **Endpoint**: `POST /api/v1/transcribe`
- **Input**: `MultipartFile` (PCM 16-bit 16kHz mono `.wav` preferred).
- **Process**:
    1. Initialize `Model` as a `@Bean` or `@Service` singleton to prevent reloading for every request.
    2. Stream bytes from `MultipartFile.getInputStream()` into the Vosk `Recognizer`.
    3. Aggregate results from `recognizer.getResult()` and `recognizer.getFinalResult()`.
- **Output**: JSON object: `{ "transcript": String }`.

### C. Configuration (`application.properties`)
- `vosk.model.path`: Path to the extracted Vosk model folder (e.g., `src/main/resources/models/vosk-model-small-en-us-0.15`).
- `server.port`: 8080

## 4. Logical Workflow
1. **Startup**: Spring context loads. `VoskService` initializes the `Model` once.
2. **Request**: User sends a `.wav` file.
3. **Transcription**:
    - Instantiate `Recognizer(model, 16000f)`.
    - Loop through input stream in 4KB chunks.
    - Extract text from the JSON returned by Vosk.
4. **Cleanup**: Close resources; return response.

## 5. Non-Functional Requirements
- **Concurrency**: Use Spring's default thread pool or Virtual Threads (Java 21).
- **Error Handling**: Return `400 Bad Request` if audio format is invalid.
- **Memory**: Ensure `-Xmx` is sufficient for the loaded model (512MB - 2GB).
