package com.example.orchestrator.service;

import com.example.orchestrator.model.FlowConfig;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class FlowConfigService {
  private final ObjectMapper mapper = new ObjectMapper();
  private final AtomicReference<Map<String, FlowConfig>> flowsRef = new AtomicReference<>();

  @PostConstruct
  public void init() { reload(); }

  public synchronized void reload() {
    try {
      File external = new File("config/flows.json");
      if (external.exists()) {
        Map<String, FlowConfig> flows = mapper.readValue(external, new TypeReference<>(){});
        flowsRef.set(flows);
        return;
      }
      try (InputStream is = getClass().getResourceAsStream("/config/flows.json")) {
        Map<String, FlowConfig> flows = mapper.readValue(is, new TypeReference<>(){});
        flowsRef.set(flows);
      }
    } catch (Exception e) {
      throw new RuntimeException("Failed to load flows.json", e);
    }
  }

  public Map<String, FlowConfig> all() { return flowsRef.get(); }

  public FlowConfig get(String id) {
    FlowConfig fc = flowsRef.get().get(id);
    if (fc == null) throw new IllegalArgumentException("Unknown flowId: " + id);
    return fc;
  }
}

