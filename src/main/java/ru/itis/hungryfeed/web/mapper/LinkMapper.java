package ru.itis.hungryfeed.web.mapper;

import org.springframework.stereotype.Component;
import ru.itis.hungryfeed.persistence.entity.LinkEntity;
import ru.itis.hungryfeed.web.model.LinkInfo;

import java.net.URI;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Component
public class LinkMapper {

    public LinkInfo convert(LinkEntity entity) {
        if (entity == null) {
            return null;
        }
        return new LinkInfo()
                .id(entity.getId())
                .url(URI.create(entity.getUrl()))
                .title(entity.getTitle())
                .fetchedAt(OffsetDateTime.of(entity.getFetchedAt(), ZoneOffset.UTC))
                .fetchInterval(entity.getFetchInterval())
                .fetchIn(entity.getFetchIn());
    }
}
