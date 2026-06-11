import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "OpenRadar",
  description: "个人机会雷达与全量信息流"
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="zh-CN">
      <body>{children}</body>
    </html>
  );
}
