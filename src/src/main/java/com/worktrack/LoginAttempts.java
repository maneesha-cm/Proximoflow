package com.worktrack;

import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

/** Locks a username for 15 minutes after 5 wrong passwords. Resets when the app restarts. */
@Component
public class LoginAttempts {
    private record Attempt(int count, Instant last) { }
    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

    public boolean isLocked(String username) {
        Attempt a = attempts.get(key(username));
        if (a == null) return false;
        if (a.last().plusSeconds(900).isBefore(Instant.now())) {
            attempts.remove(key(username));
            return false;
        }
        return a.count() >= 5;
    }

    @EventListener
    public void onFailure(AuthenticationFailureBadCredentialsEvent event) {
        attempts.merge(key(event.getAuthentication().getName()), new Attempt(1, Instant.now()),
                (old, one) -> new Attempt(old.count() + 1, Instant.now()));
    }

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        attempts.remove(key(event.getAuthentication().getName()));
    }

    private String key(String username) {
        return username.toLowerCase(Locale.ROOT);
    }
}