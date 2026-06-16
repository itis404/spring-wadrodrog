package ru.itis.hungryfeed.web.external.hackernews;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import ru.itis.hungryfeed.web.external.ExternalClientException;
import ru.itis.hungryfeed.web.external.ExternalHttpClient;
import ru.itis.hungryfeed.web.external.ExternalClientResponse;

import java.io.IOException;

/**
 * <a href="https://github.com/HackerNews/API#readme">API reference</a>
 */
@Component
public class HackerNewsClient extends ExternalHttpClient {

    public HackerNewsClient(String baseUrl) {
        super(baseUrl);
    }

    public HackerNewsAttributes getAttributes(long id) {
        ExternalClientResponse response;

        try {
            response = send(HttpMethod.GET, "/item/%s.json".formatted(id));
        } catch (IOException | InterruptedException e) {
            throw new ExternalClientException(e.getMessage());
        }

        if (response.getStatus() != HttpStatus.OK) {
            throw new ExternalClientException("Unsuccessful response: " + response.getStatus());
        }

        JsonNode object = response.getJson();

        return HackerNewsAttributes.builder()
                .type("hackerNews")
                .score(object.get("score") == null ? 0 : object.get("score").asInt())
                .comments(object.get("descendants") == null ? 0 : object.get("descendants").asInt())
                .build();
    }
}
