package com.example.todo.service;

import com.example.todo.model.User;
import com.example.todo.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public User register(User user) {
        logger.info("Регистрация пользователя: {}", user.getUsername());

        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Пользователь с таким именем уже существует");
        }

        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);

        User savedUser = userRepository.save(user);
        logger.info("Пользователь зарегистрирован: {}, ID: {}", savedUser.getUsername(), savedUser.getId());

        return savedUser;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        logger.debug("Поиск пользователя: {}", username);
        return userRepository.findByUsername(username);
    }

    @Override
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public boolean validateUser(String username, String password) {
        logger.debug("Валидация пользователя: {}", username);

        Optional<User> userOptional = userRepository.findByUsername(username);
        if (!userOptional.isPresent()) {
            logger.debug("Пользователь не найден: {}", username);
            return false;
        }

        User user = userOptional.get();
        boolean passwordMatches = passwordEncoder.matches(password, user.getPassword());

        logger.debug("Результат валидации для {}: {}", username, passwordMatches);
        return passwordMatches;
    }
}