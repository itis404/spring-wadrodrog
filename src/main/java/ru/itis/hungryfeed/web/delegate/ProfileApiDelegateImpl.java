package ru.itis.hungryfeed.web.delegate;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import ru.itis.hungryfeed.persistence.entity.ProfileEntity;
import ru.itis.hungryfeed.service.data.ProfileService;
import ru.itis.hungryfeed.service.security.AuthenticationService;
import ru.itis.hungryfeed.web.api.ProfileApiDelegate;
import ru.itis.hungryfeed.web.model.CreateProfileRequest;
import ru.itis.hungryfeed.web.model.ProfileInfo;
import ru.itis.hungryfeed.web.model.UpdateProfileRequest;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ProfileApiDelegateImpl implements ProfileApiDelegate {

    private final ProfileService profileService;
    private final AuthenticationService authenticationService;

    @Override
    public ResponseEntity<ProfileInfo> createProfile(CreateProfileRequest request) {

        long accountId = getAccountId();
        ProfileEntity profile = profileService.create(accountId, request.getName());

        ProfileInfo response = new ProfileInfo()
                .id(profile.getId())
                .name(request.getName());

        return ResponseEntity.status(201).body(response);
    }

    @Override
    public ResponseEntity<List<ProfileInfo>> listProfiles() {

        long accountId = getAccountId();
        return ResponseEntity.ok(profileService.list(accountId)
                .stream().map(entity -> new ProfileInfo(entity.getId(), entity.getName())).toList());
    }

    @Override
    public ResponseEntity<ProfileInfo> getProfile(Integer id) {

        long accountId = getAccountId();

        ProfileEntity profile = profileService.get(accountId, id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));

        return ResponseEntity.ok(new ProfileInfo().id(profile.getId()).name(profile.getName()));
    }

    @Override
    public ResponseEntity<ProfileInfo> updateProfile(Integer id, UpdateProfileRequest request) {

        long accountId = getAccountId();

        ProfileEntity profile = profileService.update(accountId, id, request.getName()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));

        return ResponseEntity.ok(new ProfileInfo().id(profile.getId()).name(profile.getName()));
    }

    @Override
    public ResponseEntity<Void> deleteProfile(Integer id) {

        long accountId = getAccountId();
        if (!profileService.delete(accountId, id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found");
        }

        return ResponseEntity.status(204).build();
    }

    private long getAccountId() throws ResponseStatusException {
        long accountId = authenticationService.getAccountId();
        if (accountId == 0) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }
        return accountId;
    }
}
