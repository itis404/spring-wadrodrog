package ru.itis.hungryfeed.web.mapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.itis.hungryfeed.persistence.entity.SubscriptionEntity;
import ru.itis.hungryfeed.service.data.InboxService;
import ru.itis.hungryfeed.web.model.SubscriptionInfo;
import ru.itis.hungryfeed.web.models.SubscriptionModel;

@Component
@RequiredArgsConstructor
@Slf4j
public class SubscriptionMapper {

    private final LinkMapper linkMapper;
    private final InboxService inboxService;

    public SubscriptionInfo convert(SubscriptionEntity entity) {
        if (entity == null) {
            return null;
        }
        return new SubscriptionInfo()
                .id(entity.getId())
                .profileId(entity.getProfile().getId())
                .name(entity.getName())
                .link(linkMapper.convert(entity.getLink()))
                .unreadCount(inboxService.getUnreadCount(entity));
    }

    public SubscriptionModel convertToModel(SubscriptionEntity entity) {
        if (entity == null) {
            return null;
        }
        return SubscriptionModel.builder()
                .id(entity.getId())
                .title(entity.getName())
                .unreadCount(inboxService.getUnreadCount(entity))
                .build();
    }
}
