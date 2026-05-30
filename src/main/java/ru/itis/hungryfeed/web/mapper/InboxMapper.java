package ru.itis.hungryfeed.web.mapper;

import org.springframework.stereotype.Component;
import ru.itis.hungryfeed.persistence.entity.InboxEntity;
import ru.itis.hungryfeed.web.model.InboxItem;

import java.net.URI;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;

@Component
public class InboxMapper {

    public InboxItem convert(InboxEntity entity) {
        if (entity == null) {
            return null;
        }

        return new InboxItem()
                .id(entity.getId())
                .title(entity.getMessage().getTitle())
                .publishedAt(OffsetDateTime.of(entity.getMessage().getPublishedAt(), ZoneOffset.UTC))
                .updatedAt(OffsetDateTime.of(entity.getMessage().getUpdatedAt(), ZoneOffset.UTC))
                .author(entity.getMessage().getAuthor())
                .categories(Arrays.asList(entity.getMessage().getCategories()))
                .url(URI.create(entity.getMessage().getUrl()))
                .summary(entity.getMessage().getSummary())
                .contents(entity.getMessage().getContents())
                .externalAttributes(entity.getMessage().getExternalAttributes())
                .read(entity.isRead());
    }
}
