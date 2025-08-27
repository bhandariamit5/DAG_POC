# Microservice Orchestrator (Spring Boot 3)

Runs A1–A4 → B1–B4 → C1–C4 against **dummy responders**, streams **SSE** events for an Angular DAG UI, and exposes summaries + NDJSON logs.

## Quick Start

```bash
# Prereqs: Java 21, Maven
mvn spring-boot:run
```

OpenAPI UI: `http://localhost:8080/swagger-ui.html`

### Start a Run

```bash
curl -s -X POST http://localhost:8080/runs -H 'Content-Type: application/json' -d '{
  "flowId":"alpha",
  "continueOnFailure": false
}'
# => { "runId": "run-..." }
```

### Stream Events (SSE)

```bash
curl -N http://localhost:8080/runs/<runId>/events
```

### Get Summary

```bash
curl -s http://localhost:8080/runs/<runId> | jq
```

### NDJSON Logs

```bash
curl -s http://localhost:8080/runs/<runId>/logs.ndjson
```

## Notes

* Dummy responders at `/mock/{stepId}` accept headers:

  * `X-Latency-Ms`: fixed delay (ms)
  * `X-Force-Fail: 1` to force 500
* `orchestrator.responderBaseUrl` points the StepExecutor back to the same service by default.
* Edit `src/main/resources/config/flows.json` or mount `config/flows.json` and call `POST /flows/reload`.


