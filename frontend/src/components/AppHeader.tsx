import Link from "next/link";
import { UserIcon } from "@/components/BottomNav";

export function AppHeader({ eyebrow, title, description }: { eyebrow: string; title: string; description: string }) {
  return (
    <header className="app-header">
      <div>
        <span className="eyebrow">{eyebrow}</span>
        <h1>{title}</h1>
        <p>{description}</p>
      </div>
      <Link className="icon-link" href="/profile" aria-label="进入个人中心">
        <UserIcon />
      </Link>
    </header>
  );
}
