import { FeedArticle } from "@/lib/api";

function formatTime(value?: string) {
  if (!value) return "未知时间";
  return new Intl.DateTimeFormat("zh-CN", { month: "2-digit", day: "2-digit", hour: "2-digit", minute: "2-digit" }).format(new Date(value));
}

function TagGroup({ label, values, strong = false }: { label: string; values?: string[]; strong?: boolean }) {
  if (!values?.length) return null;
  return <div className="ai-tag-group"><span>{label}</span><div>{values.map((value) => <em className={strong ? "strong" : ""} key={value}>{value}</em>)}</div></div>;
}

export function AiFeedCard({ item, busy, onTag }: { item: FeedArticle; busy: boolean; onTag: (force: boolean) => void }) {
  const tags = item.tags;
  const tagSucceeded = tags?.tagStatus === 1;
  return (
    <article className="content-row ai-content-row">
      <div className="content-meta">
        <span>{item.sourceName}</span><span>{formatTime(item.publishedAt ?? item.createdAt)}</span>
        {tags?.importanceScore && tags.importanceScore >= 4 ? <span className="priority-badge">重点</span> : null}
        {tags?.qualityScore && tags.qualityScore <= 2 ? <span className="low-quality-badge">低质量</span> : null}
      </div>
      <a href={item.link ?? "#"} target="_blank" rel="noreferrer"><h3>{item.title}</h3></a>
      <p className="feed-summary">{item.summary || item.content || "暂无正文摘要"}</p>
      {tagSucceeded ? (
        <div className="ai-tag-panel">
          <TagGroup label="主题" values={tags.topicTags} />
          <TagGroup label="领域" values={tags.domainTags} />
          <TagGroup label="意图" values={tags.intentTags} strong />
          <TagGroup label="实体" values={tags.entities} />
          <div className="score-row"><span>重要度 {tags.importanceScore ?? "-"}/5</span><span>质量 {tags.qualityScore ?? "-"}/5</span></div>
        </div>
      ) : <div className="untagged-note">{tags?.tagStatus === 2 ? "AI 标签生成失败，可重新尝试" : tags?.tagStatus === 0 ? "AI 标签生成中" : "尚未生成 AI 标签"}</div>}
      <button className="mini-button ai-tag-button" type="button" disabled={busy} onClick={() => onTag(Boolean(tags))}>
        {busy ? "处理中..." : tags ? "重新打标签" : "AI 打标签"}
      </button>
    </article>
  );
}
