package com.example.orchestrator.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record FlowConfig(
    String id,
    String name,
    Groups groups,
    Map<StepId, StepConfig> steps
) {
  public record Groups(java.util.List<StepId> A, java.util.List<StepId> B, java.util.List<StepId> C) {}
}

