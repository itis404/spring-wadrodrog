package ru.itis.hungryfeed.service.data;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import ru.itis.hungryfeed.persistence.entity.*;
import ru.itis.hungryfeed.persistence.repository.InboxRepository;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class InboxService {

    private final InboxRepository inboxRepository;

    public void send(SubscriptionEntity subscription, MessageEntity message) {
        log.debug("Sending message {} to subscription {}", message.getId(), subscription.getId());

        InboxEntity inbox = InboxEntity.builder()
                .subscription(subscription)
                .message(message)
                .build();

        if (!inboxRepository.existsBySubscriptionIdAndMessageId(subscription.getId(), message.getId())) {
            inboxRepository.save(inbox);
        }
    }

    public void send(SubscriptionEntity subscription, List<MessageEntity> messages) {
        log.debug("Sending {} messages to subscription {}", messages.size(), subscription.getId());

        for (MessageEntity message : messages) {
            if (!inboxRepository.existsBySubscriptionIdAndMessageId(subscription.getId(), message.getId())) {
                inboxRepository.save(InboxEntity.builder()
                        .subscription(subscription)
                        .message(message)
                        .build());
            }
        }
    }

    public void clear(SubscriptionEntity subscription) {
        inboxRepository.deleteAllBySubscriptionId(subscription.getId());
    }

    public void markAsRead(SubscriptionEntity subscription) {
        inboxRepository.markAllAsRead(subscription.getId());
    }

    public int getUnreadCount(SubscriptionEntity subscription) {
        return inboxRepository.countUnreadItems(subscription.getId());
    }

    public List<InboxEntity> list(SubscriptionEntity subscription, int page, int count) {
        return inboxRepository.findAllForFeed(subscription.getId(), PageRequest.of(page - 1, count,
                Sort.by("read").ascending())).toList();
    }

    public Optional<InboxEntity> get(long inboxId) {
        return inboxRepository.findById(inboxId);
    }

    public void delete(InboxEntity inbox) {
        inbox.setDeleted(true);
        save(inbox);
    }

    public void save(InboxEntity inbox) {
        inboxRepository.save(inbox);
    }
}
