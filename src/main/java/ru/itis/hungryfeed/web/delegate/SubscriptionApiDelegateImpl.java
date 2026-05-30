package ru.itis.hungryfeed.web.delegate;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import ru.itis.hungryfeed.persistence.entity.ProfileEntity;
import ru.itis.hungryfeed.persistence.entity.SubscriptionEntity;
import ru.itis.hungryfeed.service.data.ProfileService;
import ru.itis.hungryfeed.service.data.SubscriptionService;
import ru.itis.hungryfeed.service.feed.FeedProcessingException;
import ru.itis.hungryfeed.service.security.AuthenticationService;
import ru.itis.hungryfeed.web.api.SubscriptionApiDelegate;
import ru.itis.hungryfeed.web.mapper.SubscriptionMapper;
import ru.itis.hungryfeed.web.model.*;

import java.util.List;
import java.util.NoSuchElementException;

@Component
@RequiredArgsConstructor
@Slf4j
public class SubscriptionApiDelegateImpl implements SubscriptionApiDelegate {

    private final AuthenticationService authenticationService;
    private final ProfileService profileService;
    private final SubscriptionService subscriptionService;
    private final SubscriptionMapper subscriptionMapper;

    @Override
    public ResponseEntity<List<SubscriptionInfo>> listSubscriptions(Long profileId, Boolean unread) {

        long accountId = authenticationService.getAccountId();
        if (accountId == 0) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }

        if (profileId == null || !profileService.exists(accountId, profileId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Profile does not exist or current user does not own it");
        }

        List<SubscriptionEntity> subscriptions;
        if (unread != null) {
            subscriptions = subscriptionService.list(accountId, unread);
        } else {
            subscriptions = subscriptionService.list(profileId);
        }

        return ResponseEntity.ok(subscriptions.stream().map(subscriptionMapper::convert).toList());
    }

    @Override
    public ResponseEntity<SubscriptionInfo> addSubscription(AddSubscriptionRequest request) {

        long accountId = authenticationService.getAccountId();
        if (accountId == 0) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }

        ProfileEntity profile = profileService.get(accountId, request.getProfileId()).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Profile does not exist or current user does not own it"));

        try {
            SubscriptionEntity subscription = subscriptionService
                    .subscribe(profile, request.getUrl(), request.getName())
                    .orElseThrow();
            return ResponseEntity.status(HttpStatus.CREATED).body(subscriptionMapper.convert(subscription));
        } catch (FeedProcessingException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Error while fetching URL");
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already subscribed to that link");
        }
    }

    @Override
    public ResponseEntity<SubscriptionInfo> getSubscriptionInfo(Long id) {

        long accountId = authenticationService.getAccountId();
        if (accountId == 0) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }

        SubscriptionEntity subscription = subscriptionService.get(accountId, id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Subscription not found or user does not own it"));

        return ResponseEntity.ok(subscriptionMapper.convert(subscription));
    }

    @Override
    public ResponseEntity<Void> deleteSubscription(Long id) {
        long accountId = authenticationService.getAccountId();
        if (accountId == 0) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }

        try {
            subscriptionService.unsubscribe(accountId, id);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Subscription not found or user does not own it");
        }

        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> markSubscriptionAsRead(Long id) {
        long accountId = authenticationService.getAccountId();
        if (accountId == 0) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }

        try {
            subscriptionService.markAsRead(accountId, id);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Subscription not found or user does not own it");
        }

        return ResponseEntity.ok().build();
    }
}
