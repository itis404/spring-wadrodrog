package ru.itis.hungryfeed.web.delegate;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import ru.itis.hungryfeed.persistence.entity.LinkEntity;
import ru.itis.hungryfeed.persistence.entity.MessageEntity;
import ru.itis.hungryfeed.service.data.LinkService;
import ru.itis.hungryfeed.service.data.MessageService;
import ru.itis.hungryfeed.service.feed.FeedProcessingException;
import ru.itis.hungryfeed.service.feed.FeedService;
import ru.itis.hungryfeed.service.security.AuthenticationService;
import ru.itis.hungryfeed.web.api.LinkApiDelegate;
import ru.itis.hungryfeed.web.mapper.MessageMapper;
import ru.itis.hungryfeed.web.model.AddLinkRequest;
import ru.itis.hungryfeed.web.model.LinkInfo;
import ru.itis.hungryfeed.web.model.LinkUpdateReport;

import java.net.URI;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.NoSuchElementException;

@Component
@RequiredArgsConstructor
public class LinkApiDelegateImpl implements LinkApiDelegate {

    private final AuthenticationService authenticationService;
    private final LinkService linkService;
    private final FeedService feedService;
    private final MessageService messageService;
    private final MessageMapper messageMapper;

    @Override
    public ResponseEntity<List<LinkInfo>> listLinks(Boolean pending) {
        if (!authenticationService.isAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Insufficient privileges");
        }

        List<LinkEntity> links = pending == null ? linkService.listAll() : linkService.listAll(pending);

        List<LinkInfo> response = links.stream().map(link ->
                new LinkInfo()
                    .id(link.getId())
                    .url(URI.create(link.getUrl()))
                    .title(link.getTitle())
                    .fetchIn(link.getFetchIn())).toList();

        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<LinkInfo> getLinkInfo(Long id) {
        if (!authenticationService.isAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Insufficient privileges");
        }

        LinkEntity link = linkService.get(id).orElseThrow();

        LinkInfo response = new LinkInfo()
                .id(link.getId())
                .url(URI.create(link.getUrl()))
                .title(link.getTitle())
                .messagesCount(linkService.countMessages(link))
                .fetchedAt(OffsetDateTime.of(link.getFetchedAt(), ZoneOffset.UTC))
                .fetchInterval(link.getFetchInterval())
                .fetchIn(link.getFetchIn());

        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<LinkUpdateReport> addLink(AddLinkRequest request) {
        if (!authenticationService.isAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Insufficient privileges");
        }

        try {
            LinkEntity link = linkService.create(request.getUrl()).orElseThrow();

            LinkUpdateReport response = new LinkUpdateReport()
                    .id(link.getId())
                    .url(URI.create(link.getUrl()))
                    .title(link.getTitle());

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Link already added");
        } catch (FeedProcessingException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, e.getMessage());
        }
    }

    @Override
    public ResponseEntity<LinkUpdateReport> updateLink(Long id) {
        if (!authenticationService.isAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Insufficient privileges");
        }

        LinkEntity link = linkService.get(id).orElseThrow();
        List<MessageEntity> messages = feedService.update(link);

        linkService.save(link);
        messageService.save(messages);

        LinkUpdateReport response = new LinkUpdateReport()
                .id(link.getId())
                .url(URI.create(link.getUrl()))
                .title(link.getTitle())
                .messagesCount(messages.size())
                .messages(messages.stream().map(messageMapper::convert).toList());

        return ResponseEntity.ok(response);
    }
}
