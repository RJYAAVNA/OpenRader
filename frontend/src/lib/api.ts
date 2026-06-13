export const API_BASE_URL = (process.env.NEXT_PUBLIC_API_BASE_URL ?? "/api").replace(/\/$/, "");

async function request<T>(path: string, options?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...(options?.headers ?? {})
    },
    cache: "no-store"
  });

  if (!response.ok) {
    const body = await response.json().catch(() => ({}));
    throw new Error(body.message ?? `Request failed: ${response.status}`);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return response.json() as Promise<T>;
}

export type Source = {
  id: number;
  name: string;
  url: string;
  category: string;
  groupName: string;
  enabled: boolean;
};

export type ContentItem = {
  id: number;
  sourceName: string;
  title: string;
  url: string;
  author?: string;
  publishTime?: string;
  content?: string;
  summary?: string;
  keywords?: string;
  category: string;
  categoryLabel: string;
  opportunityType?: string;
  opportunityReason?: string;
  createdAt: string;
};

export type Page<T> = {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
};

export type FeedSource = {
  id: number;
  name: string;
  url: string;
  category?: string;
  status: number;
};

export type FeedTagSummary = {
  topicTags: string[];
  domainTags: string[];
  intentTags: string[];
  entities: string[];
  importanceScore?: number;
  qualityScore?: number;
  tagStatus: number;
};

export type FeedAiSummary = {
  summary?: string;
  status: number;
};

export type FeedArticle = {
  id: number;
  sourceId: number;
  sourceName: string;
  title: string;
  link?: string;
  author?: string;
  summary?: string;
  content?: string;
  publishedAt?: string;
  fetchedAt: string;
  category?: string;
  categoryConfidence?: number;
  readStatus: number;
  favoriteStatus: number;
  createdAt: string;
  tags?: FeedTagSummary | null;
  aiSummary?: FeedAiSummary | null;
};

export type TagCount = { tag: string; count: number };
export type TagStats = { topicTags: TagCount[]; domainTags: TagCount[]; intentTags: TagCount[] };
export type BatchTagResult = { totalCount: number; successCount: number; failedCount: number; skippedCount: number };
export type BatchSummaryResult = { totalCount: number; successCount: number; failedCount: number; skippedCount: number };
export type Interest = { type: string; name: string; score: number; behaviorCount: number; percentage: number; analyzedAt: string };
export type KeywordStat = { keyword: string; keywordType: string; articleCount: number; sourceCount: number; heatScore: number };
export type TrendStat = KeywordStat & { growthRate: number };

export type Opportunity = {
  id: number;
  title: string;
  reason: string;
  category: string;
  categoryLabel: string;
  confidence: number;
  sourceCount: number;
  sources: Array<{ id: number; name: string }>;
  createdAt: string;
};

export type Recommendation = {
  lane: string;
  laneLabel: string;
  content: ContentItem;
};

export type FetchResult = {
  sourceCount: number;
  fetchedCount: number;
  insertedCount: number;
  duplicateCount: number;
  failedCount: number;
};

export const api = {
  sources: () => request<Source[]>("/sources"),
  createSource: (source: Omit<Source, "id">) =>
    request<Source>("/sources", { method: "POST", body: JSON.stringify(source) }),
  updateSource: (id: number, source: Omit<Source, "id">) =>
    request<Source>(`/sources/${id}`, { method: "PUT", body: JSON.stringify(source) }),
  deleteSource: (id: number) => request<void>(`/sources/${id}`, { method: "DELETE" }),
  generateOpportunities: () => request<Opportunity[]>("/opportunities/generate", { method: "POST" }),
  opportunities: () => request<Opportunity[]>("/opportunities/today"),
  interests: () => request<Interest[]>("/radar/interests"),
  analyzeInterests: () => request<Interest[]>("/radar/interests/analyze", { method: "POST" }),
  keywords: () => request<KeywordStat[]>("/radar/keywords?days=30&limit=20"),
  analyzeKeywords: () => request<KeywordStat[]>("/radar/keywords/analyze?days=30", { method: "POST" }),
  trends: () => request<TrendStat[]>("/radar/trends?days=7&limit=20"),
  analyzeTrends: () => request<TrendStat[]>("/radar/trends/analyze?days=7", { method: "POST" }),
  contents: (options: { page?: number; size?: number; category?: string; sourceId?: number } = {}) => {
    const params = new URLSearchParams({
      page: String(options.page ?? 0),
      size: String(options.size ?? 10)
    });
    if (options.category) params.set("category", options.category);
    if (options.sourceId) params.set("sourceId", String(options.sourceId));
    return request<Page<ContentItem>>(`/contents?${params.toString()}`);
  },
  recommendations: () => request<Recommendation[]>("/recommendations/anti-cocoon")
  ,
  feedSources: () => request<FeedSource[]>("/feed-sources"),
  feedItems: (options: {
    pageNo?: number; pageSize?: number; sourceId?: number; topicTag?: string; domainTag?: string;
    intentTag?: string; minImportanceScore?: number; minQualityScore?: number;
    category?: string; favoriteStatus?: number; readStatus?: number;
  } = {}) => {
    const params = new URLSearchParams({
      pageNo: String(options.pageNo ?? 1),
      pageSize: String(options.pageSize ?? 10)
    });
    if (options.sourceId) params.set("sourceId", String(options.sourceId));
    if (options.topicTag) params.set("topicTag", options.topicTag);
    if (options.domainTag) params.set("domainTag", options.domainTag);
    if (options.intentTag) params.set("intentTag", options.intentTag);
    if (options.minImportanceScore) params.set("minImportanceScore", String(options.minImportanceScore));
    if (options.minQualityScore) params.set("minQualityScore", String(options.minQualityScore));
    if (options.category) params.set("category", options.category);
    if (options.favoriteStatus != null) params.set("favoriteStatus", String(options.favoriteStatus));
    if (options.readStatus != null) params.set("readStatus", String(options.readStatus));
    return request<Page<FeedArticle>>(`/feed-items?${params.toString()}`);
  },
  tagItem: (id: number, force = false) =>
    request<FeedTagSummary>(`/feed-items/${id}/tag?force=${force}`, { method: "POST" }),
  batchTagItems: (limit = 10) =>
    request<BatchTagResult>("/feed-items/tags/batch", { method: "POST", body: JSON.stringify({ limit }) }),
  tagStats: () => request<TagStats>("/feed-items/tags/stats"),
  favoriteItem: (id: number) => request<FeedArticle>(`/feed-items/${id}/favorite`, { method: "POST" }),
  unfavoriteItem: (id: number) => request<FeedArticle>(`/feed-items/${id}/unfavorite`, { method: "POST" }),
  markItemRead: (id: number) => request<FeedArticle>(`/feed-items/${id}/read`, { method: "POST" }),
  summarizeItem: (id: number, force = false) =>
    request<FeedAiSummary>(`/feed-items/${id}/summary?force=${force}`, { method: "POST" }),
  batchSummarizeItems: (limit = 10) =>
    request<BatchSummaryResult>("/feed-items/summaries/batch", { method: "POST", body: JSON.stringify({ limit }) })
};
