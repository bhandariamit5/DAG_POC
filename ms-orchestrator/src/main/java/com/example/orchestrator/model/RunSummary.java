package com.example.orchestrator.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RunSummary(
    String runId,
    String flowId,
    long startedAt,
    Long endedAt,
    Counts counts,
    Long durationMs,
    java.util.List<RunEvent> events
) {
  public record Counts(int total, int passed, int failed, int skipped) {}
}

