"use client";

import { useEffect, useState } from "react";
import { AppHeader } from "@/components/AppHeader";
import { BottomNav } from "@/components/BottomNav";
import { ContentCard } from "@/components/ContentCard";
import { CategoryTabs } from "@/components/CategoryTabs";
import { CONTENT_CATEGORIES } from "@/data/categories";
import { api, Recommendation } from "@/lib/api";

export default function DiscoverPage() {
  const [items, setItems] = useState<Recommendation[]>([]);
  const [category, setCategory] = useState("");
  useEffect(() => { void api.recommendations().then(setItems); }, []);
  const visibleItems = category ? items.filter((item) => item.content.category === category) : items;
  return (
    <main className="app-shell">
      <AppHeader eyebrow="OPENRADAR / OUTSIDE BUBBLE" title="反茧房" description="主动保留不同领域、不同观点和随机探索。" />
      <div className="system-bar"><span className="status-dot" /><span>60 / 20 / 10 / 10 探索组合</span><span className="system-count">{items.length} PICKS</span></div>
      <section className="feed-panel">
        <CategoryTabs items={CONTENT_CATEGORIES} value={category} onChange={setCategory} label="推荐内容类别" />
        <div className="feed-list">{visibleItems.map((item) => <div className="recommend-card" key={`${item.lane}-${item.content.id}`}><span className="lane">{item.laneLabel}</span><ContentCard item={item.content} /></div>)}</div>
      </section>
      <BottomNav active="discover" />
    </main>
  );
}
