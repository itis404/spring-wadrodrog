package ru.itis.hungryfeed.service.data;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import ru.itis.hungryfeed.persistence.entity.LinkEntity;
import ru.itis.hungryfeed.persistence.entity.MessageEntity;
import ru.itis.hungryfeed.persistence.repository.MessageRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@CacheConfig(cacheNames = "messages")
public class MessageService {

    private final MessageRepository messageRepository;
    private final CacheManager cacheManager;

    public void save(List<MessageEntity> messages) {

        for (MessageEntity message : messages) {
            messageRepository.findByCustomId(message.getCustomId()).ifPresent(existing -> {
                message.setId(existing.getId());
                message.setCreatedAt(existing.getCreatedAt());
            });
        }
        messageRepository.saveAll(messages);

        Cache cache = cacheManager.getCache("messages");
        if (cache != null) {
            messages.forEach(message -> cache.put(message.getId(), message));
        }
    }

    @Cacheable
    public List<MessageEntity> get(LinkEntity link, long limit) {
        return messageRepository.findAllByLinkId(link.getId(), limit);
    }
}
