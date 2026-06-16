package ru.itis.hungryfeed.service.security;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@SpringBootTest
class AuthenticationServiceTest {

    @MockitoBean
    private AuthenticationManager authenticationManager;

    @MockitoBean
    private HttpSession session;

    @MockitoBean
    private Authentication authentication;

    @Autowired
    private AuthenticationService authenticationService;

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldAuthenticateSuccessfullyAndStoreSecurityContext() {
        // Arrange
        String username = "user@example.com";
        String password = "secret";
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        // Act
        authenticationService.authenticate(session, username, password);

        // Assert
        verify(authenticationManager).authenticate(
                argThat(token -> token instanceof UsernamePasswordAuthenticationToken &&
                        Objects.equals(token.getPrincipal(), username) &&
                        Objects.equals(token.getCredentials(), password))
        );
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isSameAs(authentication);
        verify(session).setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());
    }

    @Test
    void shouldThrowBadCredentialsOnFailedAuthentication() {
        // Arrange
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        // Act & Assert
        assertThatThrownBy(() ->
                authenticationService.authenticate(session, "user@example.com", "wrong"))
                .isInstanceOf(BadCredentialsException.class);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(session, never()).setAttribute(anyString(), any());
    }

    @Test
    void shouldInvalidateSessionAndClearContextOnLogout() {
        // Arrange
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Act
        authenticationService.logout(session);

        // Assert
        verify(session).invalidate();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }
}