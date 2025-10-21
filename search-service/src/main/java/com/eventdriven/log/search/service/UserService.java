package com.eventdriven.log.search.service;

import com.eventdriven.log.common.exception.UnauthorizedException;
import com.eventdriven.log.common.exception.ValidationException;
import com.eventdriven.log.search.model.User;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Kullanıcı yönetimi servisi (In-memory)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final PasswordEncoder passwordEncoder;
    private final Map<String, User> users = new ConcurrentHashMap<>();

    @PostConstruct
    public void initializeDemoUsers() {
        // Demo kullanıcılar
        users.put("admin", User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .email("admin@example.com")
                .createdAt(LocalDateTime.now())
                .active(true)
                .build());
        
        users.put("user", User.builder()
                .username("user")
                .password(passwordEncoder.encode("user123"))
                .email("user@example.com")
                .createdAt(LocalDateTime.now())
                .active(true)
                .build());
        
        log.info("Demo users initialized: admin, user");
    }

    public User register(String username, String password, String email) {
        if (users.containsKey(username)) {
            throw new ValidationException("Username already exists");
        }

        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .email(email)
                .createdAt(LocalDateTime.now())
                .active(true)
                .build();

        users.put(username, user);
        log.info("User registered: {}", username);
        
        return user;
    }

    public User authenticate(String username, String password) {
        User user = users.get(username);
        
        if (user == null || !user.isActive()) {
            throw new UnauthorizedException("Invalid username or password");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new UnauthorizedException("Invalid username or password");
        }

        log.info("User authenticated: {}", username);
        return user;
    }

    public User findByUsername(String username) {
        return users.get(username);
    }
}

