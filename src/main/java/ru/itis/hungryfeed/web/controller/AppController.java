package ru.itis.hungryfeed.web.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ru.itis.hungryfeed.persistence.entity.ProfileEntity;
import ru.itis.hungryfeed.service.data.ProfileService;
import ru.itis.hungryfeed.service.data.SubscriptionService;
import ru.itis.hungryfeed.service.security.AuthenticationService;
import ru.itis.hungryfeed.web.mapper.SubscriptionMapper;
import ru.itis.hungryfeed.web.models.SubscriptionModel;

import java.util.List;

@Controller
@RequestMapping("/app")
@RequiredArgsConstructor
@Slf4j
public class AppController {

    private final AuthenticationService authenticationService;
    private final ProfileService profileService;
    private final SubscriptionService subscriptionService;
    private final SubscriptionMapper subscriptionMapper;

    @GetMapping
    public String showAppPage(Model model, @CookieValue(name = "profile", required = false) Long profileId) {

        long accountId = authenticationService.getAccountId();
        List<ProfileEntity> profiles = profileService.list(accountId);
        ProfileEntity profile = profiles.getFirst();
        model.addAttribute("profiles", profiles);
        if (profileId != null) {
            profile = profileService.get(accountId, profileId).orElse(profiles.getFirst());
            model.addAttribute("selectedProfile", profileId);
        }

        List<SubscriptionModel> subscriptions = subscriptionService.list(profile.getId()).stream()
                .map(subscriptionMapper::convertToModel).toList();
        model.addAttribute("subscriptions", subscriptions);

        return "app";
    }
}