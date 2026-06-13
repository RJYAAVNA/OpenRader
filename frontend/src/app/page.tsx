"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { AppHeader } from "@/components/AppHeader";
import { BottomNav } from "@/components/BottomNav";
import { api, Interest, KeywordStat, Opportunity, TrendStat } from "@/lib/api";

function confidenceLabel(value: number) {
  if (value >= 85) return "强信号";
  if (value >= 70) return "值得跟进";
  return "持续观察";
}

export default function RadarPage() {
  const [opportunities, setOpportunities] = useState<Opportunity[]>([]);
  const [loading, setLoading] = useState(true);
  const [status, setStatus] = useState("正在同步雷达");
  const [expanded, setExpanded] = useState<number[]>([]);
  const [interests, setInterests] = useState<Interest[]>([]);
  const [keywords, setKeywords] = useState<KeywordStat[]>([]);
  const [trends, setTrends] = useState<TrendStat[]>([]);

  useEffect(() => {
    void api.interests().then(setInterests);
    void api.keywords().then(setKeywords);
    void api.trends().then(setTrends);
    void api.opportunities()
      .then((data) => { setOpportunities(data); setStatus("雷达已同步"); })
      .catch((err: unknown) => setStatus(err instanceof Error ? err.message : "加载失败"))
      .finally(() => setLoading(false));
  }, []);
  async function generate() {
    setLoading(true);
    try {
      const [nextOpportunities, nextInterests, nextKeywords, nextTrends] = await Promise.all([api.generateOpportunities(), api.analyzeInterests(), api.analyzeKeywords(), api.analyzeTrends()]);
      setOpportunities(nextOpportunities); setInterests(nextInterests); setKeywords(nextKeywords); setTrends(nextTrends); setStatus("今日雷达已更新");
    }
    catch (err) { setStatus(err instanceof Error ? err.message : "生成失败"); }
    finally { setLoading(false); }
  }

  function toggleSources(id: number) {
    setExpanded((current) => current.includes(id) ? current.filter((item) => item !== id) : [...current, id]);
  }

  return (
    <main className="app-shell">
      <AppHeader eyebrow="OPENRADAR / OPPORTUNITIES" title="机会雷达" description="把多源重复信号聚合成值得关注的方向。" />
      <div className="system-bar" role="status"><span className="status-dot" /><span>{status}</span><span className="system-count">{opportunities.length} SIGNALS</span></div>
      <section className="radar-panel">
        <div className="section-heading"><div><span className="section-index">30 DAYS / INTERESTS</span><h2>关注方向</h2></div></div>
        <div className="insight-grid">{interests.slice(0, 8).map((item) => <article className="insight-card" key={`${item.type}-${item.name}`}><span>{item.type}</span><strong>{item.name}</strong><em>{Math.round(item.percentage)}%</em></article>)}</div>
        {interests.length === 0 ? <div className="empty-state">阅读或收藏文章后，更新雷达即可生成兴趣画像</div> : null}
      </section>
      <section className="radar-panel">
        <div className="section-heading"><div><span className="section-index">7 DAYS / TRENDS</span><h2>增长趋势</h2></div></div>
        <div className="insight-grid">{trends.slice(0, 8).map(item => <article className="insight-card" key={`${item.keywordType}-${item.keyword}`}><span>{item.keywordType}</span><strong>{item.keyword}</strong><em>+{Math.round(item.growthRate)}% · {item.articleCount} 篇</em></article>)}</div>
        {trends.length === 0 ? <div className="empty-state">至少需要同方向 2 篇文章才能识别趋势</div> : null}
      </section>
      <section className="radar-panel">
        <div className="section-heading"><div><span className="section-index">30 DAYS / KEYWORDS</span><h2>高频关键词</h2></div></div>
        <div className="keyword-list">{keywords.slice(0, 12).map((item, index) => <div className="keyword-row" key={`${item.keywordType}-${item.keyword}`}><b>{String(index + 1).padStart(2, "0")}</b><strong>{item.keyword}</strong><span>{item.keywordType}</span><em>{item.articleCount} 篇 / {item.sourceCount} 源</em></div>)}</div>
        {keywords.length === 0 ? <div className="empty-state">更新雷达后生成近 30 天关键词统计</div> : null}
      </section>
      <section className="radar-panel">
        <div className="section-heading"><div><span className="section-index">TODAY / SIGNALS</span><h2>今日机会</h2></div><button className={`scan-button ${loading ? "scanning" : ""}`} onClick={generate} disabled={loading}><span className="scan-icon" aria-hidden="true" />{loading ? "扫描中" : "更新雷达"}</button></div>
        <p className="section-note">信号置信度由相关内容数量与独立来源数计算，仅表示值得关注的程度。</p>
        <div className="opportunity-grid">
          {opportunities.map((item) => (
            <article className="opportunity-card" key={item.id}>
              <div className="signal-score"><strong>{item.confidence}</strong><span>% 信号置信度</span></div>
              <span className="signal-level">{confidenceLabel(item.confidence)}</span>
              <h3>{item.title}</h3><p>{item.reason}</p>
              <div className="meta">
                <span>{item.categoryLabel}</span>
                <button type="button" className="source-toggle" aria-expanded={expanded.includes(item.id)} onClick={() => toggleSources(item.id)}>{item.sourceCount} 个独立来源</button>
              </div>
              {expanded.includes(item.id) ? (
                <div className="opportunity-sources">
                  {item.sources.map((source) => <Link href={`/feed?sourceId=${source.id}`} key={source.id}>{source.name}</Link>)}
                </div>
              ) : null}
            </article>
          ))}
        </div>
      </section>
      <BottomNav active="radar" />
    </main>
  );
}
