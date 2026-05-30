package ru.itis.hungryfeed.web.external;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.util.MultiValueMap;
import org.springframework.util.MultiValueMapAdapter;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Slf4j
public class ExternalHttpClient {

    private final HttpClient client = HttpClient.newHttpClient();
    private final String baseUrl;

    protected ExternalClientResponse send(HttpMethod method, String path) throws IOException, InterruptedException {
        return send(method, path, List.of());
    }

    protected ExternalClientResponse send(HttpMethod method, String path, MultiValueMap<String, String> params)
            throws IOException, InterruptedException {
        return send(method, path, params, List.of());
    }

    protected ExternalClientResponse send(HttpMethod method, String path, List<Map.Entry<String, String>> headers)
            throws IOException, InterruptedException {
        return send(method, path, new MultiValueMapAdapter<>(Map.of()), headers);
    }

    protected ExternalClientResponse send(
            HttpMethod method,
            String path,
            MultiValueMap<String, String> params,
            List<Map.Entry<String, String>> headers)
            throws IOException, InterruptedException {

        URI uri = UriComponentsBuilder.newInstance()
                .uri(URI.create(baseUrl + path))
                .queryParams(params)
                .build()
                .toUri();

        log.debug("Send HTTP {} request to {}", method, uri);

        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .method(method.name(), HttpRequest.BodyPublishers.noBody())
                .uri(uri);

        for (Map.Entry<String, String> header : headers) {
            requestBuilder.setHeader(header.getKey(), header.getValue());
        }

        HttpRequest request = requestBuilder.build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        return ExternalClientResponse.builder()
                .status(HttpStatus.valueOf(response.statusCode()))
                .json(new ObjectMapper().readTree(response.body()))
                .build();
    }
}
