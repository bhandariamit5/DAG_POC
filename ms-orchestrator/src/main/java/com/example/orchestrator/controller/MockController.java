package com.example.orchestrator.controller;

import com.example.orchestrator.model.StepId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/mock")
public class MockController {

  @RequestMapping(path="/{stepId}", method={RequestMethod.GET, RequestMethod.POST})
  public ResponseEntity<Map<String,Object>> mock(
      @PathVariable StepId stepId,
      @RequestHeader(name="X-Latency-Ms", required=false) Integer latencyMs,
      @RequestHeader(name="X-Force-Fail", required=false) String forceFail,
      @RequestHeader Map<String,String> headers,
      @RequestBody(required=false) Map<String,Object> body
  ) throws InterruptedException {
    int delay = (latencyMs!=null)? latencyMs : 50 + (int)(Math.random()*250);
    Thread.sleep(delay);
    boolean fail = "1".equals(forceFail);
    if (fail) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
          "stepId", stepId.name(),
          "ok", false,
          "error", "Forced failure",
          "latencyMs", delay,
          "echo", Map.of("headers", headers, "body", body)
      ));
    }
    return ResponseEntity.ok(Map.of(
        "stepId", stepId.name(),
        "ok", true,
        "latencyMs", delay,
        "echo", Map.of("headers", headers, "body", body)
    ));
  }
}

