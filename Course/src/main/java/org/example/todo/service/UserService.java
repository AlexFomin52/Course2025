package com.example.todo.service;

import com.example.todo.model.User;
import java.util.Optional;

public interface UserService {
    User register(User user);
    Optional<User> findByUsername(String username);
    Optional<User> findById(Long id);
    boolean validateUser(String username, String password);
}