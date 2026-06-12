# AI Summary Test Guide

AI summaries reuse the AI provider configuration documented in `AI_TAG_TEST.md`.
Enable DeepSeek before starting the backend:

```powershell
$env:OPENRADAR_AI_ENABLED="true"
$env:OPENRADAR_AI_PROVIDER="deepseek"
$env:DEEPSEEK_API_KEY="your-deepseek-api-key"
```

## API Examples

```bash
curl -X POST "http://localhost:8080/api/feed-items/1/summary"
curl -X POST "http://localhost:8080/api/feed-items/1/summary?force=true"
curl -X POST "http://localhost:8080/api/feed-items/summaries/batch" \
  -H "Content-Type: application/json" -d '{"limit":20}'
curl "http://localhost:8080/api/feed-items/1/summary"
```

Successful summaries contain 100-300 characters. An invalid model response is retried with a corrective prompt.
Failures are stored with status `FAILED` and can be retried with `force=true`.

## Verification

```powershell
.\.tools\apache-maven-3.9.9\bin\mvn.cmd -f backend\pom.xml clean test
cd frontend
npm run lint
npm run build
```

The `/feed` page prioritizes the AI summary when one is available and provides single-item generation,
regeneration, and batch generation controls.
