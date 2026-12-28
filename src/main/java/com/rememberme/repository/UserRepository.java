package com.rememberme.repository;

import com.rememberme.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsernameIgnoreCase(String username);
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByUsernameIgnoreCase(String username);
    boolean existsByEmailIgnoreCase(String email);

    default Optional<User> findByIdentifier(String identifier) {
        String trimmed = identifier.trim();
        return trimmed.contains("@")
                ? findByEmailIgnoreCase(trimmed)
                : findByUsernameIgnoreCase(trimmed);
    }
}
