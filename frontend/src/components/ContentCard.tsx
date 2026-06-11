import { ContentItem } from "@/lib/api";

function formatTime(value?: string) {
  if (!value) return "未知时间";
  return new Intl.DateTimeFormat("zh-CN", { month: "2-digit", day: "2-digit", hour: "2-digit", minute: "2-digit" }).format(new Date(value));
}

function fallbackAdvice(item: ContentItem) {
  const advice: Record<string, string> = {
    AI: "建议：判断它是否能缩短现有工作流，并寻找一周内可验证的应用场景。",
    INVESTMENT: "建议：核验信息来源与风险，不把单条资讯作为投资依据。",
    BUSINESS: "建议：关注需求变化、竞争格局和可执行的下一步验证。",
    OTHER: "建议：先判断与你当前目标的相关性，再决定是否深入阅读。"
  };
  return advice[item.category] ?? advice.OTHER;
}

export function ContentCard({ item }: { item: ContentItem }) {
  const generatedAdvice = !item.opportunityReason || item.opportunityReason.startsWith("该内容出现可行动信号");
  return (
    <article className="content-row">
      <div className="content-meta"><span>{item.sourceName}</span><span>{formatTime(item.publishTime ?? item.createdAt)}</span><span className="tag">{item.categoryLabel}</span></div>
      <a href={item.url} target="_blank" rel="noreferrer"><h3>{item.title}</h3></a>
      <div className="insight-block"><span>内容总结</span><p>{item.summary || item.content || "暂无摘要"}</p></div>
      <div className="advice-block"><span>智能建议</span><p>{generatedAdvice ? fallbackAdvice(item) : item.opportunityReason}</p></div>
    </article>
  );
}
