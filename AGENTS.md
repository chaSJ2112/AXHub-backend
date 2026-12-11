# AGENTS.md

Guidance for AI coding agents working in this repository. (Same content as CLAUDE.md, for tools that read this filename instead.)

## Commands

```
./mvnw compile                 # compile only
./mvnw test                    # run tests
./mvnw test -Dtest=ClassName    # run a single test class
./mvnw spring-boot:run          # run the API locally on :8080
```

JAVA_HOME must point at a JDK 25 install (the project targets `java.version=25` in pom.xml); an older JDK on PATH will fail the build with a release-version error.

## Architecture

This is the backend half of the AX Hub toy project (AI-driven customer experience platform). The frontend (Vite/React, deployed to GitHub Pages) lives in the sibling repo `../AXHub` and calls this service over HTTP; this repo has no UI of its own.

**LLM integration (`src/main/java/com/axhub/backend/llm/`)**: `ChatController` exposes `POST /api/chat`, delegating to `LlmService`, which builds an Anthropic Messages API request (`AnthropicModels`) and calls it through a preconfigured `WebClient` (`config/WebClientConfig`) that already carries the `x-api-key`/`anthropic-version` headers and base URL. `AnthropicModels.MessagesRequest` maps `maxTokens` to the API's `max_tokens` via `@JsonProperty` — Jackson's native record support picks up annotations placed directly on record components, so new fields in these request/response records need the same treatment whenever the JSON key isn't already camelCase-compatible.

**Config (`application.yml`)**: `anthropic.api-key` reads from the `ANTHROPIC_API_KEY` env var (empty by default, not committed) via `${ANTHROPIC_API_KEY:}`, and `anthropic.model`/`max-tokens` are bound through `AnthropicProperties`, a `@ConfigurationProperties` record enabled in `WebClientConfig` via `@EnableConfigurationProperties`. `cors.allowed-origins` is read in `CorsConfig` (a `WebMvcConfigurer`) and must list every origin the frontend is actually served from — currently `localhost:5173` (Vite dev, under the `/AXHub/` base path) and `https://chasj2112.github.io` (deployed frontend).

**Dependency note**: both `spring-boot-starter-webmvc` and `spring-boot-starter-webflux` are on the classpath — MVC for the REST controller, WebFlux only for its `WebClient`. The service calls currently block (`.block()` in `LlmService`) to keep the controller a plain synchronous MVC method; this is a deliberate simplification for a toy project, not an oversight.

## Working style

Act as an experienced (~5 years) developer on this codebase: careful, idiomatic, no over-engineering or speculative abstraction for a toy project at this size. Match the conventions already established here (record-based DTOs, constructor injection, config externalized via `@ConfigurationProperties`) rather than introducing a new pattern per feature.
