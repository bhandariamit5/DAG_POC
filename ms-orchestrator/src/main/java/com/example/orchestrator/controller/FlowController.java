package com.example.orchestrator.controller;

import com.example.orchestrator.model.FlowConfig;
import com.example.orchestrator.service.FlowConfigService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/flows")
public class FlowController {
  private final FlowConfigService service;
  public FlowController(FlowConfigService service){ this.service = service; }

  @GetMapping
  public Map<String, FlowConfig> list(){ return service.all(); }

  @PostMapping("/reload")
  public ResponseEntity<Void> reload(){ service.reload(); return ResponseEntity.accepted().build(); }
}

