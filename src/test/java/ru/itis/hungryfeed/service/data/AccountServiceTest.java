package ru.itis.hungryfeed.service.data;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.itis.hungryfeed.persistence.entity.AccountEntity;
import ru.itis.hungryfeed.persistence.repository.AccountRepository;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
class AccountServiceTest {

    @MockitoBean
    private AccountRepository accountRepository;

    @MockitoBean
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AccountService accountService;

    @Test
    void shouldCreateAccountWithEncodedPassword() {
        // Arrange
        String rawPassword = "secret";
        String encodedPassword = "$2a$10$...encoded...";
        String email = "user@example.com";
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);

        // Act
        accountService.create(email, rawPassword);

        // Assert
        verify(passwordEncoder).encode(rawPassword);
        verify(accountRepository).save(argThat(account ->
                account.getEmail().equals(email) && account.getPassword().equals(encodedPassword)));
    }

    @Test
    void shouldReturnTrueWhenEmailExists() {
        // Arrange
        String email = "existing@example.com";
        when(accountRepository.findByEmail(email)).thenReturn(Optional.of(new AccountEntity()));

        // Act & Assert
        assertThat(accountService.exists(email)).isTrue();
    }

    @Test
    void shouldReturnFalseWhenEmailDoesNotExist() {
        // Arrange
        String email = "nobody@example.com";
        when(accountRepository.findByEmail(email)).thenReturn(Optional.empty());

        // Acct & Assert
        assertThat(accountService.exists(email)).isFalse();
    }

    @Test
    void shouldReturnAccountWhenFound() {
        // Arrange
        String email = "found@example.com";
        AccountEntity entity = AccountEntity.builder()
                .email(email)
                .password("hash")
                .build();
        when(accountRepository.findByEmail(email))
                .thenReturn(Optional.of(entity));

        // Act
        Optional<AccountEntity> result = accountService.get(email);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.orElseThrow().getEmail()).isEqualTo(email);
    }

    @Test
    void shouldReturnEmptyWhenAccountNotFound() {
        // Arrange
        String email = "missing@example.com";
        when(accountRepository.findByEmail(email)).thenReturn(Optional.empty());

        // Act & Assert
        assertThat(accountService.get(email)).isEmpty();
    }
}