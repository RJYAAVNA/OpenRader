export const CONTENT_CATEGORIES = [
  { value: "", label: "全部" },
  { value: "AI", label: "AI" },
  { value: "SAAS", label: "SaaS" },
  { value: "BUSINESS", label: "商业" },
  { value: "GO_GLOBAL", label: "出海" },
  { value: "CROSS_BORDER_ECOMMERCE", label: "跨境电商" },
  { value: "CAREER", label: "职业发展" },
  { value: "ENGLISH", label: "英语" },
  { value: "INVESTMENT", label: "投资" },
  { value: "OTHER", label: "其他" }
] as const;

export const SOURCE_GROUPS = [
  "未分类", "综合", "技术", "技术社区", "前端", "商业", "创投商业", "科技商业",
  "科技资讯", "科技生活", "产品", "创业", "效率工具", "个人成长", "文化娱乐"
] as const;
