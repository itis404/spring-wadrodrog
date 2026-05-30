package ru.itis.hungryfeed.web.delegate;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import ru.itis.hungryfeed.service.security.AuthenticationService;
import ru.itis.hungryfeed.web.api.SessionApiDelegate;
import ru.itis.hungryfeed.web.model.CreateSessionRequest;
import ru.itis.hungryfeed.web.model.SessionInfo;

@Component
@RequiredArgsConstructor
public class SessionApiDelegateImpl implements SessionApiDelegate {

    private final AuthenticationService authenticationService;
    private final HttpServletRequest request;

    @Override
    public ResponseEntity<Void> login(CreateSessionRequest createSessionRequest) {
        HttpSession session = request.getSession();
        authenticationService.authenticate(session,
                createSessionRequest.getEmail(), createSessionRequest.getPassword());
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<SessionInfo> getSession() {
        UserDetails details = authenticationService.getDetails().orElseThrow(
                () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated"));
        SessionInfo info = new SessionInfo()
                .email(details.getUsername())
                .role(details.getAuthorities().toString());
        return ResponseEntity.ok(info);
    }

    @Override
    public ResponseEntity<Void> logout() {
        HttpSession session = request.getSession(false);
        if (session != null) {
            authenticationService.logout(session);
        }
        return ResponseEntity.noContent().build();
    }
}
