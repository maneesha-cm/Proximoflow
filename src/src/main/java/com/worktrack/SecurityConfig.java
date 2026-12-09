package com.worktrack;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(UserRepository users, LoginAttempts attempts) {
        return username -> {
            User u = users.findByUsernameIgnoreCase(username)
                    .orElseThrow(() -> new UsernameNotFoundException("Unknown user"));
            return org.springframework.security.core.userdetails.User
                    .withUsername(u.getUsername())
                    .password(u.getPassword())
                    .roles(u.getRole().name())
                    .disabled(!u.isActive())
                    .accountLocked(attempts.isLocked(username))
                    .build();
        };
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http, UserRepository users) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/style.css", "/board.js", "/error").permitAll()
                        .requestMatchers("/users/**").hasRole("ADMIN")
                        .requestMatchers("/companies/*/tasks/new", "/companies/*/tasks/*/delete").hasAnyRole("ADMIN", "MANAGER")
                        .anyRequest().authenticated())
                .formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
                .headers(h -> h.contentSecurityPolicy(csp -> csp.policyDirectives(
                        "default-src 'self'; frame-ancestors 'none'; form-action 'self'")))
                .addFilterBefore(accountCheck(users), AuthorizationFilter.class);
        return http.build();
    }

    /** Ends a session at once if an admin disables the account or changes its role. */
    private OncePerRequestFilter accountCheck(UserRepository users) {
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                            FilterChain chain) throws ServletException, IOException {
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
                    boolean valid = users.findByUsernameIgnoreCase(auth.getName())
                            .filter(User::isActive)
                            .filter(u -> auth.getAuthorities().stream()
                                    .anyMatch(a -> a.getAuthority().equals("ROLE_" + u.getRole().name())))
                            .isPresent();
                    if (!valid) {
                        SecurityContextHolder.clearContext();
                        if (request.getSession(false) != null) request.getSession().invalidate();
                        response.sendRedirect(request.getContextPath() + "/login");
                        return;
                    }
                }
                chain.doFilter(request, response);
            }
        };
    }
}