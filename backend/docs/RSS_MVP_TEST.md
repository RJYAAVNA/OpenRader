# RSS Aggregation MVP Test Guide

The backend currently uses Spring Data JPA. Rome was already present in `pom.xml`, so no new RSS parser dependency is required.

## Database

- PostgreSQL/Flyway migration: `src/main/resources/db/migration/V3__rss_aggregation_mvp.sql`
- MySQL 8 reference DDL: `docs/rss-mvp-mysql.sql`
- Local H2: tables are created automatically by Hibernate under the `local` profile.

## Configuration

```yaml
openradar:
  rss:
    connect-timeout-millis: 5000
    read-timeout-millis: 15000
    user-agent: OpenRadarBot/0.1
    scheduler-cron: 0 0/30 * * * ?
```

## Start Locally

```powershell
.\.tools\apache-maven-3.9.9\bin\mvn.cmd -f backend\pom.xml spring-boot:run -Dspring-boot.run.profiles=local
```

## API Examples

Create and validate a source:

```http
POST /api/feed-sources
Content-Type: application/json

{
  "name": "Hacker News",
  "url": "https://news.ycombinator.com/rss",
  "category": "tech"
}
```

Fetch it manually:

```http
POST /api/feed-sources/1/fetch
```

Query unread articles:

```http
GET /api/feed-items?sourceId=1&readStatus=0&pageNo=1&pageSize=20
```

Update article state:

```http
POST /api/feed-items/1/read
POST /api/feed-items/1/unread
POST /api/feed-items/1/favorite
POST /api/feed-items/1/unfavorite
```

## Automated Verification

```powershell
.\.tools\apache-maven-3.9.9\bin\mvn.cmd -f backend\pom.xml test
```

`FeedMvpIntegrationTest` verifies source creation, first fetch insertion, repeated-fetch deduplication, read status, and favorite status.
