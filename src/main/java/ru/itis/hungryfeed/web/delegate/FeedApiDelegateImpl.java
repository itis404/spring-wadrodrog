package ru.itis.hungryfeed.web.delegate;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import ru.itis.hungryfeed.persistence.entity.InboxEntity;
import ru.itis.hungryfeed.persistence.entity.SubscriptionEntity;
import ru.itis.hungryfeed.service.data.*;
import ru.itis.hungryfeed.service.security.AuthenticationService;
import ru.itis.hungryfeed.web.api.FeedApiDelegate;
import ru.itis.hungryfeed.web.mapper.InboxMapper;
import ru.itis.hungryfeed.web.model.FeedInfo;
import ru.itis.hungryfeed.web.model.InboxItem;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FeedApiDelegateImpl implements FeedApiDelegate {

    private final AuthenticationService authenticationService;
    private final ProfileService profileService;
    private final SubscriptionService subscriptionService;
    private final InboxService inboxService;
    private final InboxMapper inboxMapper;

    @Override
    public ResponseEntity<List<FeedInfo>> getFeed(Long profileId) {

        long accountId = authenticationService.getAccountId();
        if (accountId == 0) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }

        if (profileId != null && !profileService.exists(accountId, profileId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Profile does not exist or current user does not own it");
        }

        List<SubscriptionEntity> subscriptions = subscriptionService.list(profileId == null ? accountId : profileId, false);
        List<FeedInfo> response = subscriptions.stream().map(subscription -> new FeedInfo()
                .id(subscription.getId())
                .name(subscription.getName())
                .unreadCount(inboxService.getUnreadCount(subscription))).toList();

        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<List<InboxItem>> readFeed(Long id, Integer page, Integer count) {

        long accountId = authenticationService.getAccountId();
        if (accountId == 0) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }

        SubscriptionEntity subscription = subscriptionService.get(accountId, id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));

        if (page == null || page < 1) {
            page = 1;
        }
        if (count == null || count < 1) {
            count = 50;
        }

        List<InboxEntity> inbox = inboxService.list(subscription, page, count);

        List<InboxItem> response = inbox.stream().map(inboxMapper::convert).toList();

        return ResponseEntity.ok(response);
    }
}
