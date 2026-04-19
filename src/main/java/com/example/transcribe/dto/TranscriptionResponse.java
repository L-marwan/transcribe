package com.example.transcribe.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TranscriptionResponse(
    @JsonProperty("transcript")
    String transcript
) {}
