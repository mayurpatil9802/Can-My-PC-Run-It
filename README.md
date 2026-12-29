# Can-My-PC-Run-It
A fast, lightweight web app to compare your PC hardware (CPU, GPU, RAM) against game system requirements and check playability instantly.

## Chatbot service

`chatbot-service` adds a reactive SSE chatbot endpoint at `POST /api/chat`. It routes a request through the AI gateway, looks up game requirements using fuzzy title matching, searches SearXNG when current web results are needed, compares numeric CPU/GPU/RAM/storage scores, and streams a final response from the writer model.

The service is included in the root Maven reactor and listens on port `8083`. Configure `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` for MySQL and `AI_GATEWAY_BASE_URL` for the gateway. The schema is initialized from `chatbot-service/src/main/resources/schema.sql`; add hardware benchmark scores to `hardware_benchmarks` and game thresholds (scores and display names) to `games_requirements`.

The independent `searxng-manager-service` owns SearXNG's lifecycle: it checks Docker/Compose, pulls the official image if needed, reuses or starts the container, and waits for the JSON API. It exposes an internal search proxy and readiness endpoint; chatbot search is enabled only after the manager is healthy. On graceful shutdown, the manager stops only a container it started and preserves the container, image, configuration, and data volume. Search results are available at `GET /api/search?q=java` (also proxied through the frontend at `http://localhost:3000/api/search?q=java`). SearXNG settings are in `searxng/settings.yml`, with a persistent data volume and loopback-only host binding on port `9080`.

Only the manager container receives Docker Engine access through `/var/run/docker.sock`; access to this socket grants control over the Docker host and should be treated as privileged. The manager mounts the SearXNG Compose directory at `/app/searxng` to preserve settings. In the full Compose stack, it attaches SearXNG to a private Docker network; SearXNG's host port remains bound only to `127.0.0.1`. The UI service is published on host port `8086` to avoid port conflicts (its container port remains `8080`).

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

`ai-gateway` is the provider-independent WebFlux entry point at `POST /api/ai/generate`. It accepts `{"prompt":"...","model":"main","jsonResponse":false}` and returns a stable `{"text":"...","model":"main"}` response. The chatbot uses the `fast` and `main` model aliases; actual provider/model details, API credentials, auth header and prefix, request format, endpoint, timeout, and rate-limit window are configured in `ai-gateway/src/main/resources/application.yml` (environment-variable overrides are supported). The default provider is Groq's OpenAI-compatible API using `openai/gpt-oss-120b`. The gateway loads `AI_PROVIDER_API_KEY` from the repository-root `.env` when run directly, or receives it from Docker Compose; `.env.example` is only a template. Never put a real key in source control. A missing key now returns a clear 503 configuration error instead of sending an unauthenticated request to the provider. Rate limiting is per client IP and per gateway instance.

Run the gateway on port `8084` with `AI_PROVIDER_API_KEY` set in `.env` or the process environment. Provider credentials are never sent by chatbot-service. `AI_FAST_MODEL` and `AI_MAIN_MODEL` select the provider model names without changing Java code.

## Game catalog APIs

`game-details-service` runs on port `8082`. It supports release-date lookup at `/api/games/list/games/by-release-date?releaseDate=...`, paginated sorting at `/api/games/list/games?sortBy=gameName&direction=ASC`, catalog search at `/api/games/list/games/search?q=...`, and filtering at `/api/games/list/games/filter?isFree=true&platform=windows&releaseDate=...`. `platform` accepts `windows`, `mac`, or `linux`; at least one filter is required. `/api/games/list/games/compare?appids=123,456` compares two to five game IDs. `/api/games/list/games/top?column=metacriticScore&limit=20&direction=DESC` returns the selected values ranked by Metacritic score; supported columns are `appid`, `gameName`, `metacriticScore`, and `recommendations`. Page size is capped at 200 and top results at 500.

## User service

`user-service` runs on port `8085`. It provides `POST /api/auth/signup`, `POST /api/auth/login`, and JWT-protected `GET`/`PUT /api/auth/profile`. Signup requires email, display name, and a password of 12-72 characters. Profile updates accept email and display name. Use `Authorization: Bearer <accessToken>` for profile requests. Passwords are stored as BCrypt hashes; access tokens expire after one hour. Set `JWT_SECRET` to a random secret of at least 32 UTF-8 bytes before starting the service, and configure the `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` environment variables for MySQL. The service initializes the `app_users` table from `user-service/src/main/resources/schema.sql`.

## Run the full stack

Install Docker Desktop, copy `.env.example` to a new repository-root `.env`, then edit `.env` (Spring services do not read `.env.example`). Set `MYSQL_ROOT_PASSWORD`, `JWT_SECRET` to a strong random value of at least 32 bytes, and optionally `AI_PROVIDER_API_KEY` to your Groq API key to enable AI chat. Generate a JWT secret with `openssl rand -hex 32`. The default `AI_FAST_MODEL` and `AI_MAIN_MODEL` are both `openai/gpt-oss-120b`; change them in `.env` if needed. Never commit your real API key or `.env`. Set `MYSQL_USERNAME` in `.env` to configure the shared application database username; it defaults to `root`. The shared datasource settings are defined once in `docker-compose.yml`, and all database-backed services use them. MySQL does not create a custom username from this setting, so create/grant that user in MySQL before changing `MYSQL_USERNAME`. Also, changing `MYSQL_ROOT_PASSWORD` after MySQL has initialized its persistent volume does not change MySQL's existing root password; update the MySQL account password as well. Directly started database-backed Spring services load `.env` from the repository or service directory; explicit `SPRING_DATASOURCE_*` environment variables take precedence. From the repository root, run `docker compose up --build`; open the React app at `http://localhost:3000`. This starts MySQL, all Spring services, and the frontend. The separate `searxng-manager-service` owns SearXNG's Docker lifecycle; chatbot waits for that service to be healthy and calls its internal search API. Stop the stack with `Ctrl+C` or `docker compose stop`; SearXNG's image, container, settings, and volume are preserved.

To run the chatbot directly on the host, start Docker Desktop and launch the manager before the chatbot from the repository root:

```sh
docker compose up -d mysql ai-gateway
mvn -f searxng-manager-service/pom.xml spring-boot:run
```

In another terminal:

```sh
mvn -f chatbot-service/pom.xml spring-boot:run
```

The manager automatically starts and stops SearXNG. Set `SEARXNG_AUTO_START=false` to use an already-running SearXNG without Docker management, `SEARXNG_AUTO_STOP=false` to leave a managed container running after manager shutdown, or `SEARXNG_ENABLED=false` to disable management/search. If running the manager from an IDE on macOS and it cannot find Docker, set `SEARXNG_DOCKER_EXECUTABLE` in the root `.env` or IDE environment to the exact output of `which docker`. Leave it as `docker` when running through Docker Compose. The manager configuration defaults are in `searxng-manager-service/src/main/resources/application.properties`; chatbot search settings are in `chatbot-service/src/main/resources/application.properties`.

To verify lifecycle and search, inspect `docker compose logs searxng-manager-service`, then query `curl --get --data-urlencode 'q=java' http://127.0.0.1:8083/api/search`. Check manager readiness at `http://127.0.0.1:8087/internal/health` and SearXNG directly at `http://127.0.0.1:9080/search?q=java&format=json`. Stop the full stack with `docker compose stop` and verify the preserved container with `docker compose -f searxng/docker-compose.yml ps --all`. Docker Engine, Docker Compose v2, and network access to the image registry are required for first startup.
