# AI Tagging Test Guide

AI tagging is disabled by default. DeepSeek is the default provider. Configure it before starting the backend:

```powershell
$env:OPENRADAR_AI_ENABLED="true"
$env:OPENRADAR_AI_PROVIDER="deepseek"
$env:DEEPSEEK_API_KEY="your-deepseek-api-key"
```

Switch to OpenAI without changing code:

```powershell
$env:OPENRADAR_AI_PROVIDER="openai"
$env:OPENAI_API_KEY="your-openai-api-key"
```

Use another OpenAI-compatible endpoint:

```powershell
$env:OPENRADAR_AI_PROVIDER="custom"
$env:CUSTOM_AI_API_KEY="your-api-key"
$env:CUSTOM_AI_BASE_URL="https://your-provider.example.com/v1"
$env:CUSTOM_AI_MODEL="your-model"
```

Built-in presets:

| Provider | API key | Base URL | Default model |
| --- | --- | --- | --- |
| `deepseek` | `DEEPSEEK_API_KEY` | `https://api.deepseek.com` | `deepseek-chat` |
| `openai` | `OPENAI_API_KEY` | `https://api.openai.com/v1` | `gpt-4o-mini` |
| `custom` | `CUSTOM_AI_API_KEY` | `CUSTOM_AI_BASE_URL` | `CUSTOM_AI_MODEL` |

`OPENRADAR_AI_API_KEY`, `OPENRADAR_AI_BASE_URL`, and `OPENRADAR_AI_MODEL` override the selected preset. This is useful for a temporary proxy or model change.

## API Examples

```bash
curl -X POST "http://localhost:8080/api/feed-items/1/tag"
curl -X POST "http://localhost:8080/api/feed-items/1/tag?force=true"
curl -X POST "http://localhost:8080/api/feed-items/tags/batch" \
  -H "Content-Type: application/json" -d '{"limit":20}'
curl "http://localhost:8080/api/feed-items/1/tag"
curl "http://localhost:8080/api/feed-items/tags/stats"
curl "http://localhost:8080/api/feed-items?topicTag=AI&minImportanceScore=4"
```

When AI is disabled, manual and batch endpoints return `503` with `AI tagging is disabled`. When the API key is missing, they return `503` with `AI API key is not configured`.

## Verification

```powershell
.\.tools\apache-maven-3.9.9\bin\mvn.cmd -f backend\pom.xml test
cd frontend
npm run build
```

The `/feed` page uses `/api/feed-items` and supports tag display, filtering, single-item tagging, retagging, and batch tagging.
Successful AI output must include 3-5 unique topic tags.
