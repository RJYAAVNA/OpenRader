export type CatalogSource = {
  name: string;
  url: string;
  group: string;
};

// Curated from weekend-project-space/top-rss-list, keeping distinct, clearly named sources.
export const RSS_CATALOG: CatalogSource[] = [
  { name: "知乎每日精选", url: "https://www.zhihu.com/rss", group: "综合" },
  { name: "阮一峰的网络日志", url: "https://www.ruanyifeng.com/blog/atom.xml", group: "技术" },
  { name: "少数派", url: "https://sspai.com/feed", group: "科技生活" },
  { name: "美团技术团队", url: "https://tech.meituan.com/feed", group: "技术" },
  { name: "V2EX", url: "https://v2ex.com/index.xml", group: "技术社区" },
  { name: "爱范儿", url: "https://www.ifanr.com/feed", group: "科技商业" },
  { name: "机核", url: "https://www.gcores.com/rss", group: "文化娱乐" },
  { name: "Solidot", url: "https://www.solidot.org/index.rss", group: "科技" },
  { name: "云风的 BLOG", url: "http://blog.codingnow.com/atom.xml", group: "技术" },
  { name: "小众软件", url: "https://www.appinn.com/feed/", group: "效率工具" },
  { name: "构建我的被动收入", url: "https://www.bmpi.dev/index.xml", group: "个人成长" },
  { name: "虎嗅网", url: "https://www.huxiu.com/rss/0.xml", group: "商业" },
  { name: "36氪", url: "https://36kr.com/feed", group: "创投商业" },
  { name: "DIYGod", url: "https://diygod.me/atom.xml", group: "技术" },
  { name: "Python 工匠", url: "https://www.zlovezl.cn/feeds/latest/", group: "技术" },
  { name: "IT之家", url: "https://www.ithome.com/rss/", group: "科技资讯" },
  { name: "透明创业实验", url: "https://blog.t9t.io/atom.xml", group: "创业" },
  { name: "有赞技术团队", url: "https://tech.youzan.com/rss/", group: "技术" },
  { name: "潮流周刊", url: "https://weekly.tw93.fun/rss.xml", group: "科技生活" },
  { name: "CSS-Tricks", url: "https://css-tricks.com/feed/", group: "前端" },
  { name: "Julia Evans", url: "https://jvns.ca/atom.xml", group: "技术" },
  { name: "Anthony Fu", url: "https://antfu.me/feed.xml", group: "前端" },
  { name: "钛媒体", url: "https://www.tmtpost.com/feed", group: "科技商业" },
  { name: "人人都是产品经理", url: "https://www.woshipm.com/feed", group: "产品" }
];
