package com.example.orchestrator.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RunEvent(
    String runId,
    StepId stepId,
    RunStatus status,
    Long tStart,
    Long tEnd,
    Long durationMs,
    HttpInfo http,
    String error
) {
  public record HttpInfo(Integer status, Integer size) {}
}

