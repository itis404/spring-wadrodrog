package ru.itis.hungryfeed.web.models;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode
public class SubscriptionModel {
    private final long id;
    private final String title;
    private final int unreadCount;
}
