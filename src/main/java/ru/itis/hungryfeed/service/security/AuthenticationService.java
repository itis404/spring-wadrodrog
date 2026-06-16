package ru.itis.hungryfeed.service.security;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import ru.itis.hungryfeed.persistence.entity.AccountEntity;
import ru.itis.hungryfeed.service.data.AccountService;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final AccountService accountService;

    public void authenticate(HttpSession session, String username, String password) throws BadCredentialsException {
        AbstractAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(username, password);
        Authentication auth = authenticationManager.authenticate(authToken);
        SecurityContextHolder.getContext().setAuthentication(auth);
        session.setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());
    }

    public Optional<UserDetails> getDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() ||
                authentication instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDetails userDetails) {
            return Optional.of(userDetails);
        } else {
            return Optional.empty();
        }
    }

    public void logout(HttpSession session) {
        session.invalidate();
        SecurityContextHolder.clearContext();
    }

    public long getAccountId() {
        UserDetails details = getDetails().orElse(null);
        if (details == null) {
            return 0;
        }

        AccountEntity account = accountService.get(details.getUsername()).orElse(null);
        if (account == null) {
            return 0;
        }

        return account.getId();
    }

    public boolean isAdmin() {
        UserDetails details = getDetails().orElse(null);
        if (details == null) {
            return false;
        }

        return details.getAuthorities().contains(new SimpleGrantedAuthority("ADMIN"));
    }
}
