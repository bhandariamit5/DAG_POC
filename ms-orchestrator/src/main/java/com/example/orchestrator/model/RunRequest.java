package com.example.orchestrator.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RunRequest(
    @NotBlank String flowId,
    EnvConfig env,
    Boolean continueOnFailure,
    Map<StepId, StepOverride> overrides,
    Auth auth
) {
  public record StepOverride(java.util.Map<String,String> headers, Object body, Integer timeoutMs, Boolean forceFail, Integer latencyMs) {}
  public record Auth(String bearer) {}
}

