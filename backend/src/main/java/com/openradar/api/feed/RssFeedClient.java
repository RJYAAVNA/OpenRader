package com.openradar.api.feed;

import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLConnection;

@Component
public class RssFeedClient {
    private final int connectTimeoutMillis;
    private final int readTimeoutMillis;
    private final String userAgent;

    public RssFeedClient(
            @Value("${openradar.rss.connect-timeout-millis:5000}") int connectTimeoutMillis,
            @Value("${openradar.rss.read-timeout-millis:15000}") int readTimeoutMillis,
            @Value("${openradar.rss.user-agent:OpenRadarBot/0.1}") String userAgent) {
        this.connectTimeoutMillis = connectTimeoutMillis;
        this.readTimeoutMillis = readTimeoutMillis;
        this.userAgent = userAgent;
    }

    public SyndFeed fetch(String url) {
        URI uri = validateUrl(url);
        try {
            URLConnection connection = uri.toURL().openConnection();
            connection.setConnectTimeout(connectTimeoutMillis);
            connection.setReadTimeout(readTimeoutMillis);
            connection.setRequestProperty("User-Agent", userAgent);
            connection.setRequestProperty("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml, */*");
            if (connection instanceof HttpURLConnection http) {
                http.setInstanceFollowRedirects(true);
            }
            try (InputStream input = connection.getInputStream(); XmlReader reader = new XmlReader(input)) {
                return new SyndFeedInput().build(reader);
            }
        } catch (Exception exception) {
            throw new IllegalArgumentException("无法拉取或解析 RSS 地址: " + conciseMessage(exception), exception);
        }
    }

    public URI validateUrl(String url) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("RSS 地址不能为空");
        }
        try {
            URI uri = URI.create(url.trim());
            if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                    || uri.getHost() == null) {
                throw new IllegalArgumentException("RSS 地址必须是有效的 HTTP/HTTPS URL");
            }
            return uri;
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("RSS 地址格式不合法", exception);
        }
    }

    private String conciseMessage(Exception exception) {
        String message = exception.getMessage();
        return message == null || message.isBlank() ? exception.getClass().getSimpleName() : message;
    }
}
