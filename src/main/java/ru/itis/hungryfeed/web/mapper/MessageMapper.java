package ru.itis.hungryfeed.web.mapper;

import com.rometools.rome.feed.synd.SyndCategory;
import com.rometools.rome.feed.synd.SyndContent;
import com.rometools.rome.feed.synd.SyndEntry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.itis.hungryfeed.persistence.entity.LinkEntity;
import ru.itis.hungryfeed.persistence.entity.MessageEntity;
import ru.itis.hungryfeed.web.model.MessageInfo;

import java.net.URI;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;

@Component
@Slf4j
public class MessageMapper {
    public MessageInfo convert(MessageEntity message) {
        if (message == null) {
            return null;
        }
        return new MessageInfo()
                .id(message.getId())
                .customId(message.getCustomId())
                .publishedAt(OffsetDateTime.of(message.getPublishedAt(), ZoneOffset.UTC))
                .updatedAt(OffsetDateTime.of(message.getPublishedAt(), ZoneOffset.UTC))
                .title(message.getTitle())
                .url(URI.create(message.getUrl()));
    }

    public MessageEntity convert(SyndEntry entry, LinkEntity link) {
        MessageEntity message = new MessageEntity();

        message.setLink(link);
        message.setCustomId(entry.getUri());
        message.setUrl(entry.getLink());
        message.setTitle(entry.getTitle());
        message.setAuthor(entry.getAuthor().isBlank() ? null : entry.getAuthor());
        message.setCategories(entry.getCategories().stream().map(SyndCategory::getName).toArray(String[]::new));

        Date publishedDate = entry.getPublishedDate() == null ? entry.getUpdatedDate() : entry.getPublishedDate();
        Date updatedDate = entry.getUpdatedDate() == null ? entry.getPublishedDate() : entry.getUpdatedDate();
        message.setPublishedAt(LocalDateTime.ofInstant(publishedDate.toInstant(), ZoneOffset.UTC));
        message.setUpdatedAt(LocalDateTime.ofInstant(updatedDate.toInstant(), ZoneOffset.UTC));

        if (entry.getDescription() != null) {
            if (!entry.getDescription().getType().contains("html")) {
                log.warn("Message {} has description of unknown type: {}",
                        message.getCustomId(), entry.getDescription().getType());
            }
            message.setSummary(entry.getDescription().getValue());
        }

        StringBuilder contents = new StringBuilder();
        for (SyndContent content : entry.getContents()) {
            if (!content.getType().contains("html")) {
                log.warn("Message {} has contents of unknown type: {}",
                        message.getCustomId(), content.getType());
            }
            contents.append(content.getValue()).append("<br><br>");
        }
        message.setContents(contents.isEmpty() ? null : contents.toString());

        return message;
    }

}
