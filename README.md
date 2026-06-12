# OpenRadar

OpenRadar is a personal opportunity radar. The current RSS MVP supports feed-source management, RSS/Atom fetching,
deduplicated article storage, article browsing, and optional AI-generated structured tags.

## Tech Stack

- Backend: Spring Boot 3.3, Java 21, Spring Data JPA, Flyway, Rome
- Database: PostgreSQL in the default profile, H2 in the local profile
- Frontend: Next.js, React, TypeScript

## Local Start

```powershell
.\.tools\apache-maven-3.9.9\bin\mvn.cmd -f backend\pom.xml package
java -jar backend\target\openradar-api-0.1.0-SNAPSHOT.jar --spring.profiles.active=local
cd frontend
npm run dev
```

- Frontend: http://localhost:3000
- Backend: http://localhost:8080
- AI-tagged RSS stream: http://localhost:3000/feed

## RSS MVP APIs

```http
POST   /api/feed-sources
GET    /api/feed-sources
POST   /api/feed-sources/{id}/fetch
GET    /api/feed-items
POST   /api/feed-items/{id}/read
POST   /api/feed-items/{id}/favorite
```

## AI Tagging

AI tagging is disabled by default and uses DeepSeek when enabled:

```powershell
$env:OPENRADAR_AI_ENABLED="true"
$env:OPENRADAR_AI_PROVIDER="deepseek"
$env:DEEPSEEK_API_KEY="your-deepseek-api-key"
```

The backend supports `deepseek`, `openai`, and `custom` OpenAI-compatible providers. Switch providers with
`OPENRADAR_AI_PROVIDER`; see [backend/docs/AI_TAG_TEST.md](backend/docs/AI_TAG_TEST.md) for all variables and API examples.

```http
POST /api/feed-items/{id}/tag
POST /api/feed-items/{id}/tag?force=true
POST /api/feed-items/tags/batch
GET  /api/feed-items/{id}/tag
GET  /api/feed-items/tags/stats
GET  /api/feed-items?topicTag=AI&minImportanceScore=4

POST /api/feed-items/{id}/summary
POST /api/feed-items/{id}/summary?force=true
POST /api/feed-items/summaries/batch
GET  /api/feed-items/{id}/summary
```

See `backend/docs/RSS_MVP_TEST.md`, `backend/docs/AI_TAG_TEST.md`, and `backend/docs/AI_SUMMARY_TEST.md`
for configuration, curl examples, and verification.

## Validation

```powershell
.\.tools\apache-maven-3.9.9\bin\mvn.cmd -f backend\pom.xml test
cd frontend
npm run build
```

AI tagging does not run synchronously during RSS fetching. The separate scheduler processes recent untagged articles,
and manual endpoints remain available for single-item tagging and batch processing.
