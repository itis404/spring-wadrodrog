package ru.itis.hungryfeed.web.external.hackernews;

import lombok.*;

@RequiredArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode
public class HackerNewsAttributes {
    public String type;
    public int score;
    public int comments;
}
