package com.example.orchestrator.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record EnvConfig(String baseUrl, java.util.Map<String,String> headers) {}

