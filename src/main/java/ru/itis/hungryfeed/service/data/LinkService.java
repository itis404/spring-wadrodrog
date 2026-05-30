package ru.itis.hungryfeed.service.data;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.itis.hungryfeed.persistence.entity.MessageEntity;
import ru.itis.hungryfeed.service.feed.FeedProcessingException;
import ru.itis.hungryfeed.persistence.entity.LinkEntity;
import ru.itis.hungryfeed.persistence.repository.LinkRepository;
import ru.itis.hungryfeed.service.feed.FeedService;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class LinkService {

    private final LinkRepository linkRepository;
    private final FeedService feedService;
    private final MessageService messageService;

    public Optional<LinkEntity> create(URI uri) throws FeedProcessingException {

        if (linkRepository.existsByUrl(uri.toString())) {
            return Optional.empty();
        }

        LinkEntity link = LinkEntity.builder()
                .url(uri.toString())
                .build();

        List<MessageEntity> messages = feedService.update(link);
        linkRepository.save(link);
        messageService.save(messages);

        return Optional.of(link);
    }

    public Optional<LinkEntity> get(URI url) {
        return linkRepository.findByUrl(url.toString());
    }

    public Optional<LinkEntity> get(long id) {
        return linkRepository.findById(id);
    }

    public List<LinkEntity> listAll() {
        return linkRepository.findAll();
    }

    public List<LinkEntity> listAll(boolean pending) {
        if (pending) {
            return linkRepository.findAllPending(Instant.now());
        }
        return linkRepository.findAllNotPending(Instant.now());
    }

    public void save(LinkEntity link) {
        linkRepository.save(link);
    }

    public long countMessages(LinkEntity link) {
        return linkRepository.countMessages(link.getId());
    }
}
