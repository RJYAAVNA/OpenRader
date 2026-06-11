"use client";

import { useEffect, useState } from "react";
import { AppHeader } from "@/components/AppHeader";
import { BottomNav } from "@/components/BottomNav";
import { ContentCard } from "@/components/ContentCard";
import { CategoryTabs } from "@/components/CategoryTabs";
import { CONTENT_CATEGORIES } from "@/data/categories";
import { api, ContentItem } from "@/lib/api";

export default function FeedPage() {
  const [items, setItems] = useState<ContentItem[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const [category, setCategory] = useState("");
  const [sourceId, setSourceId] = useState<number | undefined>();
  const [sourceName, setSourceName] = useState("");
  const [sourceReady, setSourceReady] = useState(false);

  useEffect(() => {
    void Promise.resolve().then(() => {
      const selectedSource = Number(new URLSearchParams(window.location.search).get("sourceId")) || undefined;
      setSourceId(selectedSource);
      setSourceReady(true);
    });
  }, []);

  useEffect(() => {
    if (sourceId) {
      void api.sources().then((sources) => setSourceName(sources.find((source) => source.id === sourceId)?.name ?? `来源 #${sourceId}`));
    }
  }, [sourceId]);

  useEffect(() => {
    if (!sourceReady) return;
    void api.contents({ page, size: 10, category, sourceId })
      .then((result) => {
        setItems(result.content);
        setTotalPages(result.totalPages);
        setTotalElements(result.totalElements);
        window.scrollTo({ top: 0, behavior: "smooth" });
      })
      .finally(() => setLoading(false));
  }, [page, category, sourceId, sourceReady]);

  function selectCategory(value: string) {
    setLoading(true);
    setCategory(value);
    setPage(0);
  }

  function clearSource() {
    setLoading(true);
    setSourceId(undefined);
    setSourceName("");
    setPage(0);
    window.history.replaceState(null, "", "/feed");
  }

  return (
    <main className="app-shell">
      <AppHeader eyebrow="OPENRADAR / FULL STREAM" title="全量信息流" description="保留所有内容，不让算法替你隐藏世界。" />
      <div className="system-bar"><span className="status-dot" /><span>{loading ? "正在读取" : "信息流已同步"}</span><span className="system-count">{totalElements} ITEMS</span></div>
      <section className="feed-panel">
        <CategoryTabs items={CONTENT_CATEGORIES} value={category} onChange={selectCategory} label="内容类别" />
        {sourceId ? <div className="active-filter"><span>来源：{sourceName}</span><button type="button" onClick={clearSource}>清除筛选</button></div> : null}
        <div className="feed-list">{items.map((item) => <ContentCard item={item} key={item.id} />)}</div>
        <nav className="pagination" aria-label="信息流分页">
          <button disabled={loading || page === 0} onClick={() => { setLoading(true); setPage(page - 1); }}>上一页</button>
          <span>{totalPages === 0 ? 0 : page + 1} / {totalPages}</span>
          <button disabled={loading || page + 1 >= totalPages} onClick={() => { setLoading(true); setPage(page + 1); }}>下一页</button>
        </nav>
      </section>
      <BottomNav active="feed" />
    </main>
  );
}
