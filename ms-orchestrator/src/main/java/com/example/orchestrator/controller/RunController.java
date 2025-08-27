package com.example.orchestrator.controller;

import com.example.orchestrator.model.RunEvent;
import com.example.orchestrator.model.RunRequest;
import com.example.orchestrator.model.RunSummary;
import com.example.orchestrator.service.RunService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/runs")
public class RunController {
  private final RunService runService;
  public RunController(RunService runService) { this.runService = runService; }

  @PostMapping
  public ResponseEntity<Map<String,String>> start(@Valid @RequestBody RunRequest req) {
    String id = runService.startRun(req);
    return ResponseEntity.status(201).body(Map.of("runId", id));
  }

  @GetMapping(value="/{id}/events", produces=MediaType.TEXT_EVENT_STREAM_VALUE)
  public Flux<RunEvent> events(@PathVariable String id) {
    return runService.stream(id);
  }

  @GetMapping("/{id}")
  public RunSummary summary(@PathVariable String id) {
    return runService.summary(id);
  }

  @PostMapping("/{id}/cancel")
  public ResponseEntity<Void> cancel(@PathVariable String id) {
    runService.cancel(id);
    return ResponseEntity.accepted().build();
  }

  @GetMapping(value="/{id}/logs.ndjson", produces="application/x-ndjson")
  public ResponseEntity<byte[]> logs(@PathVariable String id) {
    String ndjson = runService.logsNdjson(id);
    return ResponseEntity.ok(ndjson.getBytes(StandardCharsets.UTF_8));
  }
}

