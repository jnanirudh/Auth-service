package com.learn.auth_service.dao;

import com.learn.auth_service.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AuthDao extends JpaRepository<User, Integer> {

    // Used during LOGIN — find a user by their username to verify password
    Optional<User> findByUsername(String username);

    // Used during REGISTER — check if the username is already taken
    boolean existsByUsername(String username);

    // Used during REGISTER — check if the email is already registered
    boolean existsByEmail(String email);

    // Used during token validation — look up a user by email (JWT subject)
    Optional<User> findByEmail(String email);
}
