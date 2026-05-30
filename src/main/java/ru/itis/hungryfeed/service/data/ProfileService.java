package ru.itis.hungryfeed.service.data;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.itis.hungryfeed.persistence.entity.AccountEntity;
import ru.itis.hungryfeed.persistence.entity.ProfileEntity;
import ru.itis.hungryfeed.persistence.repository.ProfileRepository;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;

    public ProfileEntity create(long accountId, String name) {
        ProfileEntity profile = ProfileEntity.builder()
                .account(new AccountEntity(accountId))
                .name(name)
                .build();

        return profileRepository.save(profile);
    }

    public List<ProfileEntity> list(long accountId) {
        return profileRepository.findAllByAccountId(accountId);
    }

    public Optional<ProfileEntity> get(long accountId, long profileId) {
        return profileRepository.findByAccountIdAndId(accountId, profileId);
    }

    public boolean exists(long accountId, long profileId) {
        return get(accountId, profileId).isPresent();
    }

    public Optional<ProfileEntity> update(long accountId, long profileId, String name) {
        ProfileEntity profile = get(accountId, profileId).orElse(null);
        if (profile == null) {
            return Optional.empty();
        }

        profile.setName(name.trim());
        profileRepository.save(profile);
        return Optional.of(profile);
    }

    public boolean delete(long accountId, long profileId) {

        ProfileEntity profile = get(accountId, profileId).orElse(null);
        if (profile == null) {
            return false;
        }

        profileRepository.delete(profile);
        return true;
    }
}
