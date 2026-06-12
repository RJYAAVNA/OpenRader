"use client";

import { useCallback, useEffect, useState } from "react";
import { AppHeader } from "@/components/AppHeader";
import { BottomNav } from "@/components/BottomNav";
import { AiFeedCard } from "@/components/AiFeedCard";
import { api, FeedArticle, TagStats } from "@/lib/api";

const emptyStats: TagStats = { topicTags: [], domainTags: [], intentTags: [] };
const categories = ["AI", "商业", "技术", "金融", "创业"];

export default function FeedPage() {
  const [items, setItems] = useState<FeedArticle[]>([]);
  const [stats, setStats] = useState<TagStats>(emptyStats);
  const [page, setPage] = useState(1);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [topicTag, setTopicTag] = useState("");
  const [domainTag, setDomainTag] = useState("");
  const [intentTag, setIntentTag] = useState("");
  const [minImportance, setMinImportance] = useState(0);
  const [minQuality, setMinQuality] = useState(0);
  const [category, setCategory] = useState("");
  const [favoritesOnly, setFavoritesOnly] = useState(false);
  const [readOnly, setReadOnly] = useState(false);
  const [sourceId] = useState<number | undefined>(() => {
    if (typeof window === "undefined") return undefined;
    return Number(new URLSearchParams(window.location.search).get("sourceId")) || undefined;
  });
  const [busyId, setBusyId] = useState<number | null>(null);
  const [summaryBusyId, setSummaryBusyId] = useState<number | null>(null);
  const [favoriteBusyId, setFavoriteBusyId] = useState<number | null>(null);
  const [batching, setBatching] = useState(false);
  const [summaryBatching, setSummaryBatching] = useState(false);
  const [status, setStatus] = useState("AI 标签默认关闭，可配置环境变量后启用");

  const load = useCallback(async () => {
    const result = await api.feedItems({
      pageNo: page, pageSize: 10, sourceId, topicTag, domainTag, intentTag,
      minImportanceScore: minImportance || undefined, minQualityScore: minQuality || undefined
      , category: category || undefined
      , favoriteStatus: favoritesOnly ? 1 : undefined
      , readStatus: readOnly ? 1 : undefined
    });
    setItems(result.content);
    setTotalPages(result.totalPages);
    setTotalElements(result.totalElements);
  }, [page, sourceId, topicTag, domainTag, intentTag, minImportance, minQuality, category, favoritesOnly, readOnly]);

  const loadStats = useCallback(async () => setStats(await api.tagStats()), []);

  useEffect(() => {
    void api.feedItems({
      pageNo: page, pageSize: 10, sourceId, topicTag, domainTag, intentTag,
      minImportanceScore: minImportance || undefined, minQualityScore: minQuality || undefined
      , category: category || undefined
      , favoriteStatus: favoritesOnly ? 1 : undefined
      , readStatus: readOnly ? 1 : undefined
    }).then((result) => {
      setItems(result.content);
      setTotalPages(result.totalPages);
      setTotalElements(result.totalElements);
    }).catch((error: Error) => setStatus(error.message));
  }, [page, sourceId, topicTag, domainTag, intentTag, minImportance, minQuality, category, favoritesOnly, readOnly]);

  useEffect(() => {
    void api.tagStats().then(setStats).catch((error: Error) => setStatus(error.message));
  }, []);

  function updateFilter(setter: (value: string) => void, value: string) {
    setter(value);
    setPage(1);
  }

  async function tagItem(item: FeedArticle, force: boolean) {
    setBusyId(item.id);
    try {
      await api.tagItem(item.id, force);
      setStatus(force ? "文章标签已重新生成" : "文章标签已生成");
      await Promise.all([load(), loadStats()]);
    } catch (error) {
      setStatus(error instanceof Error ? error.message : "AI 标签处理失败");
    } finally {
      setBusyId(null);
    }
  }

  async function batchTag() {
    setBatching(true);
    try {
      const result = await api.batchTagItems(10);
      setStatus(`批量完成：成功 ${result.successCount}，失败 ${result.failedCount}`);
      await Promise.all([load(), loadStats()]);
    } catch (error) {
      setStatus(error instanceof Error ? error.message : "批量处理失败");
    } finally {
      setBatching(false);
    }
  }

  async function summarizeItem(item: FeedArticle, force: boolean) {
    setSummaryBusyId(item.id);
    try {
      await api.summarizeItem(item.id, force);
      setStatus(force ? "文章摘要已重新生成" : "文章摘要已生成");
      await load();
    } catch (error) {
      setStatus(error instanceof Error ? error.message : "AI 摘要处理失败");
    } finally {
      setSummaryBusyId(null);
    }
  }

  async function batchSummarize() {
    setSummaryBatching(true);
    try {
      const result = await api.batchSummarizeItems(10);
      setStatus(`摘要批量完成：成功 ${result.successCount}，失败 ${result.failedCount}`);
      await load();
    } catch (error) {
      setStatus(error instanceof Error ? error.message : "摘要批量处理失败");
    } finally {
      setSummaryBatching(false);
    }
  }

  async function toggleFavorite(item: FeedArticle) {
    setFavoriteBusyId(item.id);
    try {
      if (item.favoriteStatus === 1) await api.unfavoriteItem(item.id);
      else await api.favoriteItem(item.id);
      setStatus(item.favoriteStatus === 1 ? "已取消收藏" : "文章已收藏");
      await load();
    } catch (error) {
      setStatus(error instanceof Error ? error.message : "收藏操作失败");
    } finally {
      setFavoriteBusyId(null);
    }
  }

  async function markRead(item: FeedArticle) {
    try {
      await api.markItemRead(item.id);
      if (readOnly) await load();
      else setItems((current) => current.map((value) => value.id === item.id ? { ...value, readStatus: 1 } : value));
    } catch (error) {
      setStatus(error instanceof Error ? error.message : "阅读记录保存失败");
    }
  }

  return (
    <main className="app-shell">
      <AppHeader eyebrow="OPENRADAR / AI TAGGED STREAM" title="AI 标签信息流" description="把 RSS 文章转成可筛选的结构化标签。" />
      <div className="system-bar"><span className="status-dot" /><span>{status}</span><span className="system-count">{totalElements} ITEMS</span></div>
      <section className="feed-panel">
        <div className="tag-toolbar">
          <label>主题<select value={topicTag} onChange={(event) => updateFilter(setTopicTag, event.target.value)}><option value="">全部</option>{stats.topicTags.map(({ tag, count }) => <option value={tag} key={tag}>{tag} ({count})</option>)}</select></label>
          <label>领域<select value={domainTag} onChange={(event) => updateFilter(setDomainTag, event.target.value)}><option value="">全部</option>{stats.domainTags.map(({ tag, count }) => <option value={tag} key={tag}>{tag} ({count})</option>)}</select></label>
          <label>意图<select value={intentTag} onChange={(event) => updateFilter(setIntentTag, event.target.value)}><option value="">全部</option>{stats.intentTags.map(({ tag, count }) => <option value={tag} key={tag}>{tag} ({count})</option>)}</select></label>
          <label>最低重要度<select value={minImportance} onChange={(event) => { setMinImportance(Number(event.target.value)); setPage(1); }}><option value="0">不限</option>{[3,4,5].map(value => <option value={value} key={value}>{value}+</option>)}</select></label>
          <label>最低质量<select value={minQuality} onChange={(event) => { setMinQuality(Number(event.target.value)); setPage(1); }}><option value="0">不限</option>{[3,4,5].map(value => <option value={value} key={value}>{value}+</option>)}</select></label>
          <label>分类<select value={category} onChange={(event) => updateFilter(setCategory, event.target.value)}><option value="">全部</option>{categories.map(value => <option value={value} key={value}>{value}</option>)}</select></label>
        </div>
        <div className="batch-actions">
          <button className="batch-tag-button" type="button" disabled={batching} onClick={batchTag}>{batching ? "批量处理中..." : "批量处理未打标签文章"}</button>
          <button className="batch-tag-button" type="button" disabled={summaryBatching} onClick={batchSummarize}>{summaryBatching ? "批量处理中..." : "批量生成未摘要文章"}</button>
        </div>
        <button className={`favorite-filter ${favoritesOnly ? "active" : ""}`} type="button" onClick={() => { setFavoritesOnly(!favoritesOnly); setPage(1); }}>
          {favoritesOnly ? "显示全部文章" : "只看收藏"}
        </button>
        <button className={`favorite-filter ${readOnly ? "active" : ""}`} type="button" onClick={() => { setReadOnly(!readOnly); setPage(1); }}>
          {readOnly ? "显示全部文章" : "只看已读"}
        </button>
        <div className="feed-list">{items.map(item => <AiFeedCard item={item} tagBusy={busyId === item.id} summaryBusy={summaryBusyId === item.id} favoriteBusy={favoriteBusyId === item.id} onTag={(force) => void tagItem(item, force)} onSummary={(force) => void summarizeItem(item, force)} onFavorite={() => void toggleFavorite(item)} onOpen={() => void markRead(item)} key={item.id} />)}</div>
        {items.length === 0 ? <div className="empty-state">当前筛选条件下暂无 RSS 文章</div> : null}
        <nav className="pagination" aria-label="信息流分页">
          <button disabled={page <= 1} onClick={() => setPage(page - 1)}>上一页</button>
          <span>{totalPages === 0 ? 0 : page} / {totalPages}</span>
          <button disabled={page >= totalPages} onClick={() => setPage(page + 1)}>下一页</button>
        </nav>
      </section>
      <BottomNav active="feed" />
    </main>
  );
}
