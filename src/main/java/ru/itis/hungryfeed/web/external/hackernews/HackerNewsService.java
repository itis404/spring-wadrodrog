package ru.itis.hungryfeed.web.external.hackernews;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.itis.hungryfeed.persistence.entity.MessageEntity;
import ru.itis.hungryfeed.web.external.ExternalClientException;

@Service
@RequiredArgsConstructor
@Slf4j
public class HackerNewsService {

    private final HackerNewsClient hackerNewsClient;

    @Value("${app.external.hacker-news.search-url}")
    private String hackerNewsSearchUrl;

    public void fetchAttributes(MessageEntity message) {
        if (message.getSummary() == null) {
            return;
        }
        int start = message.getSummary().indexOf(hackerNewsSearchUrl);
        if (start > -1) {
            long hackerNewsItemId = extractItemId(message.getSummary(), start);
            try {
                HackerNewsAttributes attributes = hackerNewsClient.getAttributes(hackerNewsItemId);
                ObjectMapper mapper = new ObjectMapper();
                message.setExternalAttributes(mapper.writeValueAsString(attributes));
            } catch (ExternalClientException e) {
                log.error("Unable to fetch Hacker News attributes: {}", e.getMessage());
            } catch (JsonProcessingException e) {
                log.error("Failed to serialize JSON: {}", e.getMessage(), e);
            }
        }
    }

    public long extractItemId(String string, int startIndex) {
        int endIndex = startIndex + hackerNewsSearchUrl.length();
        String half = string.substring(endIndex);
        try {
            return Integer.parseInt(half.substring(0, half.indexOf("\"")));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
