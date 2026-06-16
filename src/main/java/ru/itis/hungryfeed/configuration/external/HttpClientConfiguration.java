package ru.itis.hungryfeed.configuration.external;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.itis.hungryfeed.web.external.hackernews.HackerNewsClient;

@Configuration
public class HttpClientConfiguration {

    @Value("${app.external.hacker-news.api-base-url}")
    private String hackerNewsApiBaseUrl;

    @Bean
    HackerNewsClient hackerNewsClient() {
        return new HackerNewsClient(hackerNewsApiBaseUrl);
    }
}
