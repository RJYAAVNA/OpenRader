import { FeedArticle } from "@/lib/api";

function formatTime(value?: string) {
  if (!value) return "未知时间";
  return new Intl.DateTimeFormat("zh-CN", { month: "2-digit", day: "2-digit", hour: "2-digit", minute: "2-digit" }).format(new Date(value));
}

function TagGroup({ label, values, strong = false }: { label: string; values?: string[]; strong?: boolean }) {
  if (!values?.length) return null;
  return <div className="ai-tag-group"><span>{label}</span><div>{values.map((value) => <em className={strong ? "strong" : ""} key={value}>{value}</em>)}</div></div>;
}

export function AiFeedCard({
  item, tagBusy, summaryBusy, favoriteBusy, onTag, onSummary, onFavorite, onOpen
}: {
  item: FeedArticle;
  tagBusy: boolean;
  summaryBusy: boolean;
  favoriteBusy: boolean;
  onTag: (force: boolean) => void;
  onSummary: (force: boolean) => void;
  onFavorite: () => void;
  onOpen: () => void;
}) {
  const tags = item.tags;
  const tagSucceeded = tags?.tagStatus === 1;
  const aiSummary = item.aiSummary;
  const summarySucceeded = aiSummary?.status === 1 && aiSummary.summary;
  return (
    <article className="content-row ai-content-row">
      <div className="content-meta">
        <span>{item.sourceName}</span><span>{formatTime(item.publishedAt ?? item.createdAt)}</span>
        {item.readStatus === 1 ? <span className="read-badge">已读</span> : null}
        {item.category ? <span className="category-badge">{item.category}{item.categoryConfidence != null ? ` ${Math.round(item.categoryConfidence * 100)}%` : ""}</span> : null}
        {tags?.importanceScore && tags.importanceScore >= 4 ? <span className="priority-badge">重点</span> : null}
        {tags?.qualityScore && tags.qualityScore <= 2 ? <span className="low-quality-badge">低质量</span> : null}
      </div>
      <a href={item.link ?? "#"} target="_blank" rel="noreferrer" onClick={onOpen}><h3>{item.title}</h3></a>
      <div className="ai-summary-panel">
        <span>AI 摘要</span>
        <p>{summarySucceeded ? aiSummary.summary : item.summary || item.content || "暂无正文摘要"}</p>
        {!summarySucceeded ? <small>{aiSummary?.status === 2 ? "摘要生成失败，可重新尝试" : aiSummary?.status === 0 ? "摘要生成中" : "尚未生成 AI 摘要"}</small> : null}
        <button className="mini-button ai-summary-button" type="button" disabled={summaryBusy} onClick={() => onSummary(Boolean(aiSummary))}>
          {summaryBusy ? "处理中..." : aiSummary ? "重新生成摘要" : "生成 AI 摘要"}
        </button>
      </div>
      {tagSucceeded ? (
        <div className="ai-tag-panel">
          <TagGroup label="主题" values={tags.topicTags} />
          <TagGroup label="领域" values={tags.domainTags} />
          <TagGroup label="意图" values={tags.intentTags} strong />
          <TagGroup label="实体" values={tags.entities} />
          <div className="score-row"><span>重要度 {tags.importanceScore ?? "-"}/5</span><span>质量 {tags.qualityScore ?? "-"}/5</span></div>
        </div>
      ) : <div className="untagged-note">{tags?.tagStatus === 2 ? "AI 标签生成失败，可重新尝试" : tags?.tagStatus === 0 ? "AI 标签生成中" : "尚未生成 AI 标签"}</div>}
      <button className="mini-button ai-tag-button" type="button" disabled={tagBusy} onClick={() => onTag(Boolean(tags))}>
        {tagBusy ? "处理中..." : tags ? "重新打标签" : "AI 打标签"}
      </button>
      <button className={`mini-button favorite-button ${item.favoriteStatus === 1 ? "active" : ""}`} type="button" disabled={favoriteBusy} onClick={onFavorite}>
        {favoriteBusy ? "处理中..." : item.favoriteStatus === 1 ? "取消收藏" : "收藏文章"}
      </button>
    </article>
  );
}
