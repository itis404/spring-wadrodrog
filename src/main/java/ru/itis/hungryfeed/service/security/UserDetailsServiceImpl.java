package ru.itis.hungryfeed.service.security;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ru.itis.hungryfeed.configuration.security.UserDetailsImpl;
import ru.itis.hungryfeed.service.data.AccountService;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final AccountService accountService;

    @Override
    @NonNull
    public UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        return accountService.get(username)
                .map(account -> new UserDetailsImpl(account.getEmail(), account.getPassword(), account.getRole()))
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Account with email %s not found".formatted(username)));
    }
}
