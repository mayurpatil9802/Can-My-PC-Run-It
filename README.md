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

## Game catalog APIs

`game-details-service` runs on port `8082`. It supports release-date lookup at `/api/games/list/games/by-release-date?releaseDate=...`, paginated sorting at `/api/games/list/games?sortBy=gameName&direction=ASC`, catalog search at `/api/games/list/games/search?q=...`, and filtering at `/api/games/list/games/filter?isFree=true&platform=windows&releaseDate=...`. `platform` accepts `windows`, `mac`, or `linux`; at least one filter is required. `/api/games/list/games/compare?appids=123,456` compares two to five game IDs. `/api/games/list/games/top?column=metacriticScore&limit=20&direction=DESC` returns the selected values ranked by Metacritic score; supported columns are `appid`, `gameName`, `metacriticScore`, and `recommendations`. Page size is capped at 200 and top results at 500.

## User service

`user-service` runs on port `8085`. It provides `POST /api/auth/signup`, `POST /api/auth/login`, and JWT-protected `GET`/`PUT /api/auth/profile`. Signup requires email, display name, and a password of 12-72 characters. Profile updates accept email and display name. Use `Authorization: Bearer <accessToken>` for profile requests. Passwords are stored as BCrypt hashes; access tokens expire after one hour. Set `JWT_SECRET` to a random secret of at least 32 UTF-8 bytes before starting the service, and configure the `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` environment variables for MySQL. The service initializes the `app_users` table from `user-service/src/main/resources/schema.sql`.

## Run the full stack

Install Docker Desktop, copy `.env.example` to `.env`, replace `MYSQL_ROOT_PASSWORD` and `JWT_SECRET` with local values, and optionally set `AI_PROVIDER_API_KEY` and `SERPER_API_KEY` to enable AI chat and web search. From the repository root, run `docker compose up --build`; open the React app at `http://localhost:3000`. This starts MySQL, all six Spring services, and the frontend. Stop them with `Ctrl+C`, or run `docker compose down`; add `-v` only if you intend to delete the local MySQL data volume.
