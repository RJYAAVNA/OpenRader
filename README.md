# OpenRadar

OpenRadar 是一个个人机会发现系统，不是普通 RSS 阅读器。它允许用户配置 RSS 和网站 Feed，系统抓取并保留全量信息流，AI 或规则引擎只负责摘要、分类、排序和机会分析，不隐藏任何内容。

## MVP Scope

- Source CRUD：`id/name/url/category/enabled`
- RSS 抓取：ROME 解析，Jsoup 清洗正文，按 URL 去重入库
- Content 展示：全量信息流按时间倒序展示
- AI 预留：当前用规则生成 `summary/keywords/category/opportunity_type/opportunity_reason`
- Opportunity Engine：规则版今日机会卡片
- 反茧房推荐：按 60/20/10/10 分组展示，不替代全量信息流

暂不实现登录、支付、多用户、向量数据库和复杂推荐算法。

## Tech Stack

- Backend：Spring Boot 3.3, PostgreSQL, JPA, Quartz, ROME, Jsoup
- Frontend：Next.js, React, TypeScript
- AI：预留 OpenAI 接口接入点，当前为规则版

## Local Start

```powershell
docker compose up --build
```

访问：

- Frontend: http://localhost:3000
- Backend API: http://localhost:8080/api
- PostgreSQL: localhost:5432 / `openradar`

## Useful API

```http
GET    /api/sources
POST   /api/sources
PUT    /api/sources/{id}
DELETE /api/sources/{id}
POST   /api/sources/{id}/fetch

POST   /api/crawler/fetch
GET    /api/contents?size=50

GET    /api/opportunities/today
POST   /api/opportunities/generate

GET    /api/recommendations/anti-cocoon
```

## Development Order

1. Source CRUD
2. RSS 抓取
3. Content 展示
4. Opportunity Engine（规则版）

## Design Constraints

- 全量信息流必须保留，不能因为推荐或 AI 判断隐藏内容。
- 推荐和机会卡片只是排序与分析视图。
- AI 输出必须可回溯到原始内容来源。


Phase1
RSS聚合

Phase2
AI标签

Phase3
兴趣画像

Phase4
今日雷达

Phase5
周报

Phase6
趋势识别

Phase7
机会分类

Phase8
机会匹配

Phase9
机会图谱
