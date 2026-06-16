package ru.itis.hungryfeed.web.delegate;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import ru.itis.hungryfeed.persistence.entity.InboxEntity;
import ru.itis.hungryfeed.service.data.InboxService;
import ru.itis.hungryfeed.service.data.SubscriptionService;
import ru.itis.hungryfeed.service.security.AuthenticationService;
import ru.itis.hungryfeed.web.api.InboxApiDelegate;
import ru.itis.hungryfeed.web.mapper.InboxMapper;
import ru.itis.hungryfeed.web.model.InboxItem;
import ru.itis.hungryfeed.web.model.UpdateInboxItemRequest;

@Component
@RequiredArgsConstructor
public class InboxApiDelegateImpl implements InboxApiDelegate {

    private final AuthenticationService authenticationService;
    private final SubscriptionService subscriptionService;
    private final InboxService inboxService;
    private final InboxMapper inboxMapper;

    @Override
    public ResponseEntity<InboxItem> getInboxItem(Long id) {

        long accountId = authenticationService.getAccountId();
        if (accountId == 0) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }

        InboxEntity inbox = inboxService.get(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));

        subscriptionService.get(accountId, inbox.getSubscription().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));

        return ResponseEntity.ok(inboxMapper.convert(inbox));
    }

    @Override
    public ResponseEntity<Void> updateInboxItem(Long id, UpdateInboxItemRequest request) {

        long accountId = authenticationService.getAccountId();
        if (accountId == 0) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }

        InboxEntity inbox = inboxService.get(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));

        subscriptionService.get(accountId, inbox.getSubscription().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));

        if (request.getRead() != null) {
            inbox.setRead(request.getRead());
        }

        inboxService.save(inbox);

        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<Void> deleteInboxItem(Long id) {

        long accountId = authenticationService.getAccountId();
        if (accountId == 0) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }

        InboxEntity inbox = inboxService.get(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));

        subscriptionService.get(accountId, inbox.getSubscription().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));

        inboxService.delete(inbox);

        return ResponseEntity.noContent().build();
    }
}
