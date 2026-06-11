import Link from "next/link";

export function BottomNav({ active }: { active: "radar" | "feed" | "discover" }) {
  return (
    <nav className="bottom-nav" aria-label="主导航">
      <Link className={active === "radar" ? "active" : ""} href="/">
        <RadarIcon />
        <span>机会雷达</span>
      </Link>
      <Link className={active === "feed" ? "active" : ""} href="/feed">
        <FeedIcon />
        <span>全量信息流</span>
      </Link>
      <Link className={active === "discover" ? "active" : ""} href="/discover">
        <DiscoverIcon />
        <span>反茧房</span>
      </Link>
    </nav>
  );
}

export function UserIcon() {
  return <svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="8" r="4" /><path d="M4.5 21a7.5 7.5 0 0 1 15 0" /></svg>;
}

function RadarIcon() {
  return <svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="8" /><circle cx="12" cy="12" r="3" /><path d="M12 4v8l5 3" /></svg>;
}

function FeedIcon() {
  return <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 6h14M5 12h14M5 18h9" /></svg>;
}

function DiscoverIcon() {
  return <svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="8" /><path d="m15 9-2 4-4 2 2-4 4-2Z" /></svg>;
}
