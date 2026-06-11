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
};
