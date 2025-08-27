package com.example.orchestrator.service;

import com.example.orchestrator.model.*;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class RunService {
  private final FlowConfigService flowConfigService;
  private final StepExecutor stepExecutor;

  public RunService(FlowConfigService flowConfigService, StepExecutor stepExecutor) {
    this.flowConfigService = flowConfigService;
    this.stepExecutor = stepExecutor;
  }

  record RunState(String runId, String flowId, long startedAt, List<RunEvent> events, Sinks.Many<RunEvent> sink, AtomicBoolean canceled) {}
  private final Map<String, RunState> runs = new ConcurrentHashMap<>();

  public String startRun(RunRequest req) {
    String runId = "run-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0,8);
    FlowConfig flow = flowConfigService.get(req.flowId());
    Sinks.Many<RunEvent> sink = Sinks.many().multicast().<RunEvent>onBackpressureBuffer();
    var state = new RunState(runId, flow.id(), System.currentTimeMillis(), new ArrayList<>(), sink, new AtomicBoolean(false));
    runs.put(runId, state);

    // Emit queued for all steps
    List<StepId> ordered = new ArrayList<>();
    ordered.addAll(flow.groups().A());
    ordered.addAll(flow.groups().B());
    ordered.addAll(flow.groups().C());
    ordered.forEach(stepId -> emit(state, new RunEvent(runId, stepId, RunStatus.queued, null, null, null, null, null)));

    // Orchestrate async
    Flux.fromIterable(ordered)
        .concatMap(stepId -> {
          if (state.canceled.get()) {
            return Flux.just(new RunEvent(runId, stepId, RunStatus.skipped, null, null, null, null, null));
          }
          boolean continueOnFailure = Boolean.TRUE.equals(req.continueOnFailure());
          if (!continueOnFailure && state.events.stream().anyMatch(e -> e.status() == RunStatus.failure)) {
            return Flux.just(new RunEvent(runId, stepId, RunStatus.skipped, null, null, null, null, null));
          }
          StepConfig sc = flow.steps().get(stepId);
          return stepExecutor.execute(stepId, sc, req, runId);
        })
        .doOnNext(ev -> emit(state, ev))
        .doOnComplete(() -> state.sink.tryEmitComplete())
        .subscribe();

    return runId;
  }

  private void emit(RunState state, RunEvent ev) {
    state.events.add(ev);
    state.sink.tryEmitNext(ev);
  }

  public Flux<RunEvent> stream(String runId) {
    var state = runs.get(runId);
    if (state == null) return Flux.error(new IllegalArgumentException("Unknown runId"));
    return Flux.fromIterable(state.events).concatWith(state.sink.asFlux());
  }

  public RunSummary summary(String runId) {
    var s = runs.get(runId);
    if (s == null) throw new IllegalArgumentException("Unknown runId");
    Long ended = s.events.stream().map(RunEvent::tEnd).filter(Objects::nonNull).max(Long::compare).orElse(null);
    int passed = (int) s.events.stream().filter(e -> e.status()==RunStatus.success).count();
    int failed = (int) s.events.stream().filter(e -> e.status()==RunStatus.failure).count();
    int skipped = (int) s.events.stream().filter(e -> e.status()==RunStatus.skipped).count();
    int total = (int) s.events.stream().filter(e -> e.status()!=RunStatus.queued).count();
    Long duration = (ended!=null) ? (ended - s.startedAt) : null;
    return new RunSummary(runId, s.flowId, s.startedAt, ended, new RunSummary.Counts(total, passed, failed, skipped), duration, s.events);
  }

  public String logsNdjson(String runId) {
    var s = runs.get(runId);
    if (s == null) throw new IllegalArgumentException("Unknown runId");
    var sb = new StringBuilder();
    com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
    for (var ev : s.events) {
      try { sb.append(mapper.writeValueAsString(ev)).append("\n"); } catch (Exception ignored) {}
    }
    return sb.toString();
  }

  public void cancel(String runId) {
    var s = runs.get(runId);
    if (s != null) s.canceled.set(true);
  }
}

