package ru.itis.hungryfeed.service.feed;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.itis.hungryfeed.persistence.entity.LinkEntity;
import ru.itis.hungryfeed.persistence.entity.MessageEntity;
import ru.itis.hungryfeed.service.data.LinkService;
import ru.itis.hungryfeed.service.data.MessageService;
import ru.itis.hungryfeed.service.data.SubscriptionService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FeedScheduler {

    private final FeedService fetchService;
    private final LinkService linkService;
    private final MessageService messageService;
    private final SubscriptionService subscriptionService;

    @Scheduled(fixedDelay = 60000)
    public void periodicCheck() {
        log.debug("Start periodic check");

        List<LinkEntity> links = linkService.listAll(true);
        for (LinkEntity link : links) {
            List<MessageEntity> messages = fetchService.update(link);
            linkService.save(link);
            messageService.save(messages);
            subscriptionService.send(messages);
        }

        log.debug("Finish periodic check");
    }
}
