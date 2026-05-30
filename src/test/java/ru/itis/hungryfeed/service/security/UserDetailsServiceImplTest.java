package ru.itis.hungryfeed.service.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.itis.hungryfeed.configuration.security.UserDetailsImpl;
import ru.itis.hungryfeed.persistence.entity.AccountEntity;
import ru.itis.hungryfeed.service.data.AccountService;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.when;

@SpringBootTest
class UserDetailsServiceImplTest {

    @MockitoBean
    private AccountService accountService;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Test
    void shouldLoadUserByUsernameWhenAccountExists() {
        // Arrange
        String email = "test@example.com";
        String password = "encoded";
        AccountEntity entity = AccountEntity.builder()
                .email(email)
                .password(password)
                .build();
        when(accountService.get(email)).thenReturn(Optional.of(entity));

        // Act
        UserDetails userDetails = userDetailsService.loadUserByUsername(email);

        // Assert
        assertThat(userDetails).isInstanceOf(UserDetailsImpl.class);
        assertThat(userDetails.getUsername()).isEqualTo(email);
        assertThat(userDetails.getPassword()).isEqualTo(password);
    }

    @Test
    void shouldThrowExceptionWhenAccountNotFound() {
        // Arrange
        String email = "nobody@example.com";
        when(accountService.get(email)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> userDetailsService.loadUserByUsername(email))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessageContaining(email);
    }
}