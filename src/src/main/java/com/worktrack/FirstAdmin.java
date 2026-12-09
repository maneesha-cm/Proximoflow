package com.worktrack;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the "admin" account on the very first start. */
@Component
public class FirstAdmin implements CommandLineRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String password;

    public FirstAdmin(UserRepository users, PasswordEncoder encoder,
                      @Value("${worktrack.admin-password}") String password) {
        this.users = users;
        this.encoder = encoder;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) return;
        if (password.length() < 10) {
            throw new IllegalStateException("Set WORKTRACK_ADMIN_PASSWORD (10+ characters) before the first start.");
        }
        users.save(new User("admin", "Administrator", encoder.encode(password), Role.ADMIN));
    }
}