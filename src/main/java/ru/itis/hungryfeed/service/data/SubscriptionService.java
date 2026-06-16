package ru.itis.hungryfeed.service.data;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.itis.hungryfeed.persistence.entity.*;
import ru.itis.hungryfeed.persistence.repository.SubscriptionRepository;
import ru.itis.hungryfeed.service.feed.FeedProcessingException;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final LinkService linkService;
    private final InboxService inboxService;
    private final MessageService messageService;

    @Value("${app.subscription-messages-limit}")
    private int subscriptionMessagesLimit;

    public Optional<SubscriptionEntity> get(long accountId, long id) {
        return subscriptionRepository.findByAccountIdAndId(accountId, id);
    }

    public List<SubscriptionEntity> list(long accountId, boolean unread) {
        if (unread) {
            return subscriptionRepository.findAllOwnedUnread(accountId);
        }
        return subscriptionRepository.findAllByAccountId(accountId);
    }

    public List<SubscriptionEntity> list(long profileId) {
        return subscriptionRepository.findAllByProfileId(profileId);
    }

    public Optional<SubscriptionEntity> subscribe(ProfileEntity profile, URI url, String name)
            throws FeedProcessingException {

        LinkEntity link = linkService.get(url).orElse(null);
        if (link == null) {
            link = linkService.create(url).orElseThrow();
        }

        if (subscriptionRepository.existsByProfileIdAndLinkId(profile.getId(), link.getId())) {
            return Optional.empty();
        }

        SubscriptionEntity subscription = subscriptionRepository.save(SubscriptionEntity.builder()
                .profile(profile)
                .link(link)
                .name(name)
                .build());

        List<MessageEntity> messages = messageService.get(link, subscriptionMessagesLimit);
        inboxService.send(subscription, messages);

        return Optional.of(subscription);
    }

    @Transactional
    public void unsubscribe(long accountId, long id) {
        SubscriptionEntity subscription = get(accountId, id).orElseThrow();
        inboxService.clear(subscription);
        subscriptionRepository.delete(subscription);
    }

    public void send(List<MessageEntity> messages) {
        messages.forEach(message ->
            subscriptionRepository.findAllByLinkId(message.getLink().getId()).forEach(subscription ->
                    inboxService.send(subscription, message)));
    }

    public void markAsRead(long accountId, long id) {
        SubscriptionEntity subscription = get(accountId, id).orElseThrow();
        inboxService.markAsRead(subscription);
    }
}
