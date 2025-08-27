package com.example.orchestrator.service;

import com.example.orchestrator.model.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;

@Service
public class StepExecutor {
  private final WebClient webClient;

  public StepExecutor(@Value("${orchestrator.responderBaseUrl:http://localhost:8080}") String baseUrl) {
    this.webClient = WebClient.builder().baseUrl(baseUrl).build();
  }

  public Flux<RunEvent> execute(StepId stepId, StepConfig sc, RunRequest req, String runId) {
    long start = System.currentTimeMillis();
    RunEvent running = new RunEvent(runId, stepId, RunStatus.running, start, null, null, null, null);
    return Mono.just(running).flux().concatWith(callResponder(stepId, sc, req, runId, start));
  }

  private Mono<RunEvent> callResponder(StepId stepId, StepConfig sc, RunRequest req, String runId, long tStart) {
    // Merge headers: env + default + overrides + auth
    java.util.Map<String,String> headers = new java.util.HashMap<>();
    if (req.env()!=null && req.env().headers()!=null) headers.putAll(req.env().headers());
    if (sc.defaultHeaders()!=null) headers.putAll(sc.defaultHeaders());
    RunRequest.StepOverride ov = (req.overrides()!=null)? req.overrides().get(stepId): null;
    if (ov!=null && ov.headers()!=null) headers.putAll(ov.headers());
    if (req.auth()!=null && req.auth().bearer()!=null) headers.put("Authorization", "Bearer " + req.auth().bearer());

    Integer latencyMs = (ov!=null)? ov.latencyMs(): null;
    Boolean forceFail = (ov!=null)? ov.forceFail(): null;
    if (latencyMs!=null) headers.put("X-Latency-Ms", String.valueOf(latencyMs));
    if (forceFail!=null && forceFail) headers.put("X-Force-Fail", "1");

    int timeoutMs = (ov!=null && ov.timeoutMs()!=null)? ov.timeoutMs(): (sc.timeoutMs()!=null? sc.timeoutMs(): 15000);

    WebClient.RequestHeadersSpec<?> spec = ("POST".equalsIgnoreCase(sc.method()))
        ? webClient.post().uri(sc.path()).contentType(MediaType.APPLICATION_JSON).bodyValue((ov!=null && ov.body()!=null)? ov.body(): (sc.defaultBody()!=null? sc.defaultBody(): java.util.Map.of("stepId", stepId.name())))
        : webClient.get().uri(sc.path());

    for (Map.Entry<String,String> e: headers.entrySet()) {
      spec = spec.header(e.getKey(), e.getValue());
    }

    return spec.exchangeToMono(resp -> {
          int code = resp.statusCode().value();
          return resp.bodyToMono(String.class).defaultIfEmpty("")
              .map(body -> new RunEvent(runId, stepId,
                  (code>=200 && code<300)? RunStatus.success: RunStatus.failure,
                  tStart,
                  System.currentTimeMillis(),
                  System.currentTimeMillis()-tStart,
                  new RunEvent.HttpInfo(code, body.getBytes().length),
                  (code>=200 && code<300)? null: ("HTTP " + code)));
        })
        .timeout(Duration.ofMillis(timeoutMs))
        .onErrorResume(ex -> Mono.just(new RunEvent(runId, stepId, RunStatus.failure, tStart, System.currentTimeMillis(), System.currentTimeMillis()-tStart, new RunEvent.HttpInfo(null, null), ex.getMessage())));
  }
}

