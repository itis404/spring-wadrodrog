package ru.itis.hungryfeed.web.external;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import org.springframework.http.HttpStatus;

@Builder
@Getter
@ToString
public class ExternalClientResponse {
    private final HttpStatus status;
    private final JsonNode json;
}