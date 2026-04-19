# Agent Instructions for ARD Voice-to-Text Microservice

## Project Overview
Java 21+ Spring Boot REST API for offline voice-to-text transcription using Vosk.

## Build Commands

```bash
# Build the project
mvnd clean compile

# Run the application
mvnd spring-boot:run

# Create executable JAR
mvnd clean package

# Skip tests during build
mvnd clean package -DskipTests
```

## Test Commands

```bash
# Run all tests
mvnd test

# Run a single test class
mvnd test -Dtest=ClassName

# Run a single test method
mvnd test -Dtest=ClassName#methodName

# Run tests matching a pattern
mvnd test -Dtest="*Test"
```

## Lint Commands

```bash
# Check code style (if Checkstyle configured)
mvnd checkstyle:check

# Format code (if Spotless configured)
mvnd spotless:apply

# Verify formatting
mvnd spotless:check
```

## Code Style Guidelines

### Imports
- Use explicit imports, avoid wildcard (`.*`)
- Group imports: java.*, javax.*, third-party, project
- Static imports last
- Remove unused imports

### Formatting
- 4 spaces for indentation (no tabs)
- 120 character line limit
- Opening brace on same line: `public void method() {`
- One blank line between methods
- No trailing whitespace

### Naming Conventions
- Classes: PascalCase (e.g., `TranscriptionService`)
- Methods/variables: camelCase (e.g., `processAudio`)
- Constants: UPPER_SNAKE_CASE (e.g., `MAX_FILE_SIZE`)
- Packages: lowercase (e.g., `com.example.transcribe`)

### Types & Annotations
- Use `var` for local variables (Java 10+)
- Use `@NonNull` / `@Nullable` annotations
- Prefer `Optional<T>` over null returns
- Use constructor injection for dependencies
- Annotate with `@Override` when applicable

### Error Handling
- Use custom exceptions extending `RuntimeException`
- Return appropriate HTTP status codes:
  - 400: Bad Request (invalid audio format)
  - 500: Internal Server Error
- Use `@ControllerAdvice` for global exception handling
- Log errors with context before throwing

### Spring Boot Conventions
- Use constructor injection (not field injection)
- Annotate service classes with `@Service`
- Use `@Transactional` for database operations
- Define beans as `@Configuration` when creating manually
- Use `application.properties` for configuration

### API Design
- REST endpoints under `/api/v{version}/`
- Use nouns in URLs (e.g., `/transcribe` not `/transcribeAudio`)
- Accept `MultipartFile` for file uploads
- Return JSON responses with consistent structure
- Document endpoints with OpenAPI annotations

### Testing
- Use JUnit 5 (Jupiter)
- Use Mockito for mocking
- Test naming: `should{ExpectedBehavior}When{Condition}`
- Use `@WebMvcTest` for controller tests
- Use `@SpringBootTest` for integration tests
- Aim for >80% code coverage

### Logging
- Use SLF4J (`LoggerFactory.getLogger(ClassName.class)`)
- Log levels: ERROR (failures), WARN (issues), INFO (events), DEBUG (details)
- Never log sensitive data (API keys, PII)
- Use parameterized logging: `log.info("Processing {}", filename)`

### Documentation
- Javadoc for public APIs and complex logic
- Use `@param`, `@return`, `@throws` tags
- Keep README updated with setup instructions

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/example/transcribe/
│   │       ├── controller/
│   │       ├── service/
│   │       ├── config/
│   │       ├── dto/
│   │       ├── exception/
│   │       └── Application.java
│   └── resources/
│       ├── application.properties
│       └── models/
└── test/
    └── java/
        └── com/example/transcribe/
```

## Environment Setup

1. Java 21+ required
2. Maven Daemon (`mvnd`) - NOT standard Maven
3. Download Vosk model to `src/main/resources/models/`
4. Set `VOSK_MODEL_PATH` environment variable or configure in `application.properties`

### Model Setup (High Accuracy)

Current project uses `vosk-model-en-us-0.22` (1.8GB, 5.69% WER):
```bash
cd src/main/resources/models
wget https://alphacephei.com/vosk/models/vosk-model-en-us-0.22.zip
unzip vosk-model-en-us-0.22.zip
rm vosk-model-en-us-0.22.zip
```

### Important Notes

- **Build Tool**: Always use `mvnd` not `mvn`
- **Java Version**: Project uses Java 25, requires ByteBuddy experimental flag for tests
- **Test Command**: `mvnd test -Dnet.bytebuddy.experimental=true`
- **Memory**: High-accuracy model requires ~16GB RAM
- **GPU**: Not supported by standard Vosk Java API (requires vosk-server or alternative ASR)

## Recent Changes & Current State

### Completed Work

1. **Model Upgrade** (Feb 8, 2026)
   - Upgraded from `vosk-model-small-en-us-0.15` to `vosk-model-en-us-0.22`
   - Accuracy improved from 9.85% to 5.69% WER
   - Model size: 1.8GB, requires ~16GB RAM
   - Location: `src/main/resources/models/vosk-model-en-us-0.22`

2. **Bug Fixes**
   - Fixed JSON parsing in `TranscriptionService.extractText()` to handle spaces in Vosk output
   - Fixed compilation error in `TranscriptionService` (removed redundant finally block)
   - Fixed `VoskConfig` to properly handle IOException from Model constructor

3. **Test Setup**
   - Created `TranscriptionServiceIntegrationTest` for real transcription testing
   - Added test audio file: `src/test/resources/test.wav`
   - Updated `ApplicationTests` to use `@MockBean` for Model

4. **Build System**
   - Updated all Maven commands from `mvn` to `mvnd`
   - Added Java 25 ByteBuddy compatibility flag for tests

### Known Issues

- **LSP Errors**: Missing `TranscriptionResponse` class imports in controller tests (non-blocking)
- **GPU Support**: Not available in standard Java Vosk API
- **Test Dependencies**: Tests require `-Dnet.bytebuddy.experimental=true` flag

## Pre-Commit Checklist

- [ ] Tests pass: `mvnd test -Dnet.bytebuddy.experimental=true`
- [ ] Code compiles without warnings
- [ ] No secrets or credentials in code
- [ ] Logging statements added for key operations
- [ ] Error handling covers edge cases
