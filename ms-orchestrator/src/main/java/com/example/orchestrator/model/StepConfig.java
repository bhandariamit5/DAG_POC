package com.example.orchestrator.model;

import jakarta.validation.constraints.NotBlank;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record StepConfig(
    StepId id,
    @NotBlank String group,
    @NotBlank String method,
    @NotBlank String path,
    java.util.Map<String,String> defaultHeaders,
    Object defaultBody,
    Integer timeoutMs
) {}

