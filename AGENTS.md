# AGENTS.md

이 저장소에서 작업하는 AI 코딩 에이전트를 위한 가이드입니다. (CLAUDE.md와 동일한 내용이며, 이 파일명을 읽는 도구를 위해 존재합니다.)

## 명령어

```
./mvnw compile                 # 컴파일만 수행
./mvnw test                    # 테스트 실행
./mvnw test -Dtest=ClassName    # 단일 테스트 클래스 실행
./mvnw spring-boot:run          # :8080에서 API 로컬 실행
```

JAVA_HOME은 JDK 25 설치 경로를 가리켜야 합니다 (pom.xml에서 `java.version=25`를 타겟으로 함). PATH에 더 낮은 버전의 JDK가 있으면 release-version 오류로 빌드가 실패합니다.

## 아키텍처

이 저장소는 AX Hub 토이 프로젝트(AI 기반 고객 경험 플랫폼)의 백엔드 부분입니다. 프론트엔드(Vite/React, GitHub Pages에 배포됨)는 형제 저장소인 `../AXHub`에 있고 이 서비스를 HTTP로 호출합니다. 이 저장소 자체에는 UI가 없습니다.

**LLM 연동 (`src/main/java/com/axhub/backend/llm/`)**: `ChatController`가 `POST /api/chat`을 노출하고 `LlmService`에 위임합니다. `LlmService`는 Anthropic Messages API 요청(`AxhubModels`)을 만들고, `x-api-key`/`anthropic-version` 헤더와 base URL이 이미 설정된 `WebClient`(`config/WebClientConfig`의 `axhubWebClient`)를 통해 호출합니다. `AxhubModels.MessagesRequest`는 `@JsonProperty`를 통해 `maxTokens`를 API의 `max_tokens`로 매핑합니다 — Jackson의 record 네이티브 지원은 record 컴포넌트에 직접 붙인 애너테이션을 인식하므로, JSON 키가 camelCase와 호환되지 않을 때는 새로 추가하는 필드에도 동일한 처리가 필요합니다.

**설정 (`application.yml`)**: `axhub.api-key`는 `${ANTHROPIC_API_KEY:}`를 통해 `ANTHROPIC_API_KEY` 환경변수를 읽고, `voyage.api-key`는 `${VOYAGE_API_KEY:}`를 통해 `VOYAGE_API_KEY`를 읽습니다(둘 다 기본값은 비어 있으며 커밋되지 않음). 실제 값은 로컬의 `.env` 파일(`spring.config.import: optional:file:.env[.properties]`로 로드, gitignore 대상)에만 둡니다. `axhub.model`/`max-tokens`와 `voyage.model`/`output-dimension`은 각각 `AxhubProperties`, `VoyageProperties`(`WebClientConfig`에서 `@EnableConfigurationProperties`로 활성화된 `@ConfigurationProperties` record)를 통해 바인딩됩니다. `cors.allowed-origins`는 `CorsConfig`(`WebMvcConfigurer`)에서 읽으며, 프론트엔드가 실제로 서빙되는 모든 origin을 나열해야 합니다 — 현재는 `localhost:5173`(Vite 개발 서버, `/AXHub/` base path 하위)과 `https://chasj2112.github.io`(배포된 프론트엔드)입니다.

**상품 RAG (`src/main/java/com/axhub/backend/{embedding,product}/`)**: `EmbeddingService`가 Voyage AI로 텍스트를 임베딩하고, `ProductRepository`가 Postgres(`pgvector`)에 저장/검색합니다(pgvector 전용 Java 클라이언트 의존성 없이 `::vector` 캐스트와 직접 만든 벡터 리터럴 문자열을 사용). `ProductSeedLoader`는 앱 시작 시 `seed/fashion-products.json`(공개 Amazon Reviews 2023 데이터셋에서 추출한 실제 상품 300개)을 임베딩해 적재하는 `CommandLineRunner`이며, 이미 적재된 id는 건너뛰어 재시작 시 이어서 채울 수 있고, Voyage AI 무결제 계정의 레이트리밋(3 RPM / 10K TPM)을 넘지 않도록 배치 사이에 지연을 둡니다. `ProductSearchController`가 `POST /api/products/search`(벡터 검색만)와 `POST /api/products/ask`(검색 결과를 컨텍스트로 넘겨 LLM이 답변)를 노출합니다.

**의존성 참고**: `spring-boot-starter-webmvc`와 `spring-boot-starter-webflux`가 둘 다 classpath에 있습니다 — REST 컨트롤러는 MVC, `WebClient`만 WebFlux를 사용합니다. 서비스 호출은 현재 블로킹 방식(`.block()`)으로, 컨트롤러를 단순한 동기 MVC 메서드로 유지하기 위한 것입니다. 이건 이 규모의 토이 프로젝트를 위한 의도적인 단순화이며, 실수로 빠뜨린 게 아닙니다.

## 작업 스타일

이 코드베이스에서는 경력 ~5년차 개발자처럼 행동하세요: 신중하고 관용적인(idiomatic) 코드를 작성하고, 이 규모의 토이 프로젝트에 과도한 설계나 추측성 추상화를 넣지 마세요. 이미 자리잡은 관례(record 기반 DTO, 생성자 주입, `@ConfigurationProperties`를 통한 설정 외부화)를 따르고, 기능마다 새로운 패턴을 들고 오지 마세요.

## 코드 스타일

- 커밋은 작게, 하나의 논리적 변경 단위로 유지하세요. 서로 관련 없는 변경을 하나의 커밋에 묶지 마세요.
- 명시적인 타입과 이름을 사용하세요 — 모호한 타입을 피하고, 주석이 없어도 의도가 드러나도록 이름을 지으세요.
- 커밋 메시지는 한국어로 작성하세요.

## 하지 말 것

- API 키/시크릿(예: `ANTHROPIC_API_KEY`, `VOYAGE_API_KEY`)을 절대 하드코딩하거나 커밋하지 마세요. 반드시 환경변수(로컬에서는 gitignore된 `.env`)에서만 가져오고, git에 커밋되는 소스나 설정 파일에는 절대 넣지 마세요.
- 커밋하거나 푸시하기 전에는 항상 먼저 물어보세요.
- 이 토이 프로젝트의 규모상 실제로 필요한 경우가 아니면 새로운 의존성/라이브러리를 추가하지 마세요 — 이미 classpath에 있는 것을 우선 사용하세요.
- 요청받은 범위를 벗어나는 파일을 리팩토링하거나 재구성하지 마세요.
