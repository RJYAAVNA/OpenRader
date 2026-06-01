/** @type {import('next').NextConfig} */
const serverApiBaseUrl = process.env.SERVER_API_BASE_URL ?? "http://localhost:8080/api";

const nextConfig = {
  output: "standalone",
  async rewrites() {
    return [
      {
        source: "/api/:path*",
        destination: `${serverApiBaseUrl}/:path*`
      }
    ];
  }
};

export default nextConfig;
