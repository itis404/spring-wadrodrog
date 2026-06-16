package ru.itis.hungryfeed.service.data;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.itis.hungryfeed.persistence.entity.AccountEntity;
import ru.itis.hungryfeed.persistence.repository.AccountRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final ProfileService profileService;

    public Optional<AccountEntity> get(String email) {
        return accountRepository.findByEmail(email);
    }

    public boolean exists(String email) {
        return get(email).isPresent();
    }

    public void create(String email, String rawPassword) {
        String hash = passwordEncoder.encode(rawPassword);

        AccountEntity account = AccountEntity.builder()
                .email(email)
                .password(hash)
                .role(AccountEntity.Role.USER)
                .build();

        account = accountRepository.save(account);

        String name = account.getEmail().substring(0, account.getEmail().indexOf("@"));
        profileService.create(account.getId(), name);
    }
}
