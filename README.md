# Can-My-PC-Run-It
A fast, lightweight web app to compare your PC hardware (CPU, GPU, RAM) against game system requirements and check playability instantly.

## Chatbot service

`chatbot-service` adds a reactive SSE chatbot endpoint at `POST /api/chat`. It routes a request through the AI gateway, looks up game requirements using fuzzy title matching, falls back to Serper when the catalog has no match, compares numeric CPU/GPU/RAM/storage scores, and streams a final response from the writer model.

The service is included in the root Maven reactor and listens on port `8083`. Configure `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` for MySQL, `AI_GATEWAY_BASE_URL` for the gateway, and `SERPER_API_KEY`. The schema is initialized from `chatbot-service/src/main/resources/schema.sql`; add hardware benchmark scores to `hardware_benchmarks` and game thresholds (scores and display names) to `games_requirements`.

Request example:

```json
{
  "query": "Can I run GTA 6?",
  "pcSpecs": {
    "cpuName": "Example CPU",
    "cpuScore": 12000,
    "gpuName": "Example GPU",
    "gpuScore": 14000,
    "ramGb": 32,
    "storageGb": 100
  }
}
```

If a CPU or GPU score is omitted, the service looks it up by component type and exact model name in `hardware_benchmarks`. Names are never used as a substitute for numeric performance comparison.

## AI gateway

`ai-gateway` is the provider-independent WebFlux entry point at `POST /api/ai/generate`. It accepts `{"prompt":"...","model":"main","jsonResponse":false}` and returns a stable `{"text":"...","model":"main"}` response. The chatbot uses the `fast` and `main` model aliases; actual provider/model details, API credentials, auth header and prefix, request format, endpoint, timeout, and rate-limit window are configured in `ai-gateway/src/main/resources/application.yml` (environment-variable overrides are supported). The default provider is Groq's OpenAI-compatible API using `openai/gpt-oss-120b`. Set `AI_PROVIDER_API_KEY` in your environment; never put the key in source control. Rate limiting is per client IP and per gateway instance.

Run the gateway on port `8084` with `AI_PROVIDER_API_KEY` set. Provider credentials are never sent by chatbot-service. `AI_FAST_MODEL` and `AI_MAIN_MODEL` select the provider model names without changing Java code.
