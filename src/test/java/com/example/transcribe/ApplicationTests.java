package com.example.transcribe;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.vosk.Model;

@SpringBootTest
class ApplicationTests {

    @MockBean
    private Model voskModel;

    @Test
    void contextLoads() {
    }
}
