"use client";

import { FormEvent, useEffect, useMemo, useState } from "react";
import { api, ContentItem, FetchResult, Opportunity, Recommendation, Source } from "@/lib/api";

type SourceForm = Omit<Source, "id">;

const emptySource: SourceForm = {
  name: "",
  url: "",
  category: "RSS",
  enabled: true
};

function formatTime(value?: string) {
  if (!value) {
    return "未知时间";
  }
  return new Intl.DateTimeFormat("zh-CN", {
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit"
  }).format(new Date(value));
}

export default function Home() {
  const [sources, setSources] = useState<Source[]>([]);
  const [opportunities, setOpportunities] = useState<Opportunity[]>([]);
  const [contents, setContents] = useState<ContentItem[]>([]);
  const [recommendations, setRecommendations] = useState<Recommendation[]>([]);
  const [form, setForm] = useState<SourceForm>(emptySource);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [loading, setLoading] = useState(false);
  const [status, setStatus] = useState("准备就绪");
  const [error, setError] = useState("");

  const enabledCount = useMemo(() => sources.filter((source) => source.enabled).length, [sources]);

  useEffect(() => {
    void loadAll();
  }, []);

  async function loadAll() {
    setLoading(true);
    setError("");
    try {
      const [sourceData, opportunityData, contentPage, recommendationData] = await Promise.all([
        api.sources(),
        api.opportunities(),
        api.contents(),
        api.recommendations()
      ]);
      setSources(sourceData);
      setOpportunities(opportunityData);
      setContents(contentPage.content);
      setRecommendations(recommendationData);
      setStatus("数据已刷新");
    } catch (err) {
      setError(err instanceof Error ? err.message : "加载失败");
    } finally {
      setLoading(false);
    }
  }

  async function saveSource(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setLoading(true);
    setError("");
    try {
      if (editingId) {
        await api.updateSource(editingId, form);
        setStatus("信息源已更新");
      } else {
        await api.createSource(form);
        setStatus("信息源已创建");
      }
      setForm(emptySource);
      setEditingId(null);
      setSources(await api.sources());
    } catch (err) {
      setError(err instanceof Error ? err.message : "保存失败");
    } finally {
      setLoading(false);
    }
  }

  async function deleteSource(id: number) {
    setLoading(true);
    setError("");
    try {
      await api.deleteSource(id);
      setSources(await api.sources());
      setStatus("信息源已删除");
    } catch (err) {
      setError(err instanceof Error ? err.message : "删除失败");
    } finally {
      setLoading(false);
    }
  }

  async function fetchAll() {
    setLoading(true);
    setError("");
    try {
      const result: FetchResult = await api.fetchAll();
      setStatus(`抓取完成：新增 ${result.insertedCount}，重复 ${result.duplicateCount}，失败源 ${result.failedCount}`);
      const [contentPage, recommendationData] = await Promise.all([api.contents(), api.recommendations()]);
      setContents(contentPage.content);
      setRecommendations(recommendationData);
    } catch (err) {
      setError(err instanceof Error ? err.message : "抓取失败");
    } finally {
      setLoading(false);
    }
  }

  async function generateOpportunities() {
    setLoading(true);
    setError("");
    try {
      setOpportunities(await api.generateOpportunities());
      setStatus("今日机会已生成");
    } catch (err) {
      setError(err instanceof Error ? err.message : "生成失败");
    } finally {
      setLoading(false);
    }
  }

  function editSource(source: Source) {
    setEditingId(source.id);
    setForm({
      name: source.name,
      url: source.url,
      category: source.category,
      enabled: source.enabled
    });
  }

  return (
    <main className="page">
      <header className="topbar">
        <div className="brand">
          <h1>OpenRadar</h1>
          <p>个人机会雷达。系统保留全量信息流，AI 与规则只负责摘要、分类、排序和机会分析。</p>
        </div>
        <div className="actions" aria-label="全局操作">
          <button type="button" onClick={fetchAll} disabled={loading}>
            抓取RSS
          </button>
          <button type="button" onClick={generateOpportunities} disabled={loading}>
            生成机会
          </button>
          <button type="button" className="secondary" onClick={loadAll} disabled={loading}>
            刷新
          </button>
        </div>
      </header>

      <div className="status" role="status">
        {error ? <span style={{ color: "var(--danger)" }}>{error}</span> : status}
      </div>

      <section className="section" aria-labelledby="opportunity-title">
        <div className="section-header">
          <div>
            <h2 id="opportunity-title">今日机会雷达</h2>
            <span>Today Opportunities · {opportunities.length} 条</span>
          </div>
          <span>{enabledCount} 个启用信息源</span>
        </div>
        {opportunities.length === 0 ? (
          <div className="empty">暂无机会卡片。先添加 RSS，执行抓取后生成机会。</div>
        ) : (
          <div className="opportunity-grid">
            {opportunities.map((item) => (
              <article className="opportunity-card" key={item.id}>
                <h3>{item.title}</h3>
                <p className="reason">{item.reason}</p>
                <div className="meta">
                  <span className="pill">{item.categoryLabel}</span>
                  <strong className="confidence">{item.confidence}%</strong>
                  <span>{item.sourceCount} 个来源</span>
                </div>
              </article>
            ))}
          </div>
        )}
      </section>

      <div className="grid" style={{ marginTop: 16 }}>
        <div className="section">
          <div className="section-header">
            <div>
              <h2>全量信息流</h2>
              <span>按时间排序，任何内容都不会被隐藏</span>
            </div>
            <span>{contents.length} 条</span>
          </div>
          <div className="stack">
            {contents.length === 0 ? (
              <div className="empty">暂无内容。添加信息源后点击“抓取RSS”。</div>
            ) : (
              contents.map((item) => <ContentRow item={item} key={item.id} />)
            )}
          </div>
        </div>

        <aside className="stack" style={{ padding: 0 }}>
          <section className="section" aria-labelledby="source-title">
            <div className="section-header">
              <div>
                <h2 id="source-title">数据源管理</h2>
                <span>RSS / 网站 Feed，Newsletter 字段预留为分类</span>
              </div>
            </div>
            <form className="source-form" onSubmit={saveSource}>
              <input
                aria-label="信息源名称"
                placeholder="名称"
                value={form.name}
                onChange={(event) => setForm({ ...form, name: event.target.value })}
                required
              />
              <input
                aria-label="RSS 地址"
                placeholder="RSS URL"
                value={form.url}
                onChange={(event) => setForm({ ...form, url: event.target.value })}
                required
              />
              <select
                aria-label="信息源分类"
                value={form.category}
                onChange={(event) => setForm({ ...form, category: event.target.value })}
              >
                <option value="RSS">RSS</option>
                <option value="Feed">网站Feed</option>
                <option value="Newsletter">Newsletter预留</option>
              </select>
              <select
                aria-label="启用状态"
                value={form.enabled ? "true" : "false"}
                onChange={(event) => setForm({ ...form, enabled: event.target.value === "true" })}
              >
                <option value="true">启用</option>
                <option value="false">停用</option>
              </select>
              <button type="submit" disabled={loading}>
                {editingId ? "更新" : "添加"}
              </button>
            </form>
            <div className="stack">
              {sources.length === 0 ? (
                <div className="empty">还没有信息源。</div>
              ) : (
                sources.map((source) => (
                  <div className="source-row" key={source.id}>
                    <div>
                      <strong>{source.name}</strong>
                      <span className="source-url">{source.url}</span>
                      <div className="meta">
                        <span className="pill">{source.category}</span>
                        <span>{source.enabled ? "启用" : "停用"}</span>
                      </div>
                    </div>
                    <div className="source-actions">
                      <button type="button" className="secondary" onClick={() => editSource(source)}>
                        编辑
                      </button>
                      <button type="button" className="danger" onClick={() => deleteSource(source.id)}>
                        删除
                      </button>
                    </div>
                  </div>
                ))
              )}
            </div>
          </section>

          <section className="section">
            <div className="section-header">
              <div>
                <h2>反茧房推荐</h2>
                <span>60 / 20 / 10 / 10 组合，不替代全量信息流</span>
              </div>
            </div>
            <div className="stack">
              {recommendations.length === 0 ? (
                <div className="empty">暂无推荐。系统需要先抓取内容。</div>
              ) : (
                recommendations.map((item) => (
                  <div className="recommendation-row" key={`${item.lane}-${item.content.id}`}>
                    <span className="lane">{item.laneLabel}</span>
                    <h3>{item.content.title}</h3>
                    <div className="meta">
                      <span>{item.content.sourceName}</span>
                      <span className="pill">{item.content.categoryLabel}</span>
                    </div>
                  </div>
                ))
              )}
            </div>
          </section>
        </aside>
      </div>
    </main>
  );
}

function ContentRow({ item }: { item: ContentItem }) {
  return (
    <article className="content-row">
      <a href={item.url} target="_blank" rel="noreferrer">
        <h3>{item.title}</h3>
      </a>
      <p className="summary">{item.summary || item.content || "暂无摘要"}</p>
      {item.opportunityReason ? <p className="reason">{item.opportunityReason}</p> : null}
      <div className="meta">
        <span>{item.sourceName}</span>
        <span>{formatTime(item.publishTime ?? item.createdAt)}</span>
        <span className="pill">{item.categoryLabel}</span>
        {item.opportunityType ? <span>{item.opportunityType}</span> : null}
        {item.keywords ? <span>{item.keywords}</span> : null}
      </div>
    </article>
  );
}
