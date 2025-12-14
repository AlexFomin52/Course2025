package com.example.todo.service;

import com.example.todo.model.User;
import com.example.todo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("testuser", "");
        testUser.setId(1L);
    }

    @Test
    void whenRegisterNewUser_thenUserIsSavedWithEncodedPassword() {
        // given
        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        when(passwordEncoder.encode("rawpassword")).thenReturn("encodedpassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // when
        User result = userService.register(testUser);

        // then
        assertThat(result).isEqualTo(testUser);
        verify(userRepository).existsByUsername("testuser");
        verify(passwordEncoder).encode("rawpassword");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void whenRegisterExistingUser_thenThrowException() {
        // given
        when(userRepository.existsByUsername("testuser")).thenReturn(true);

        // when & then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> userService.register(testUser));
        
        assertThat(exception.getMessage()).isEqualTo("Username already exists");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void whenFindByUsername_thenReturnUser() {
        // given
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        // when
        Optional<User> result = userService.findByUsername("testuser");

        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(testUser);
        verify(userRepository).findByUsername("testuser");
    }

    @Test
    void whenFindByNonExistingUsername_thenReturnEmpty() {
        // given
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        // when
        Optional<User> result = userService.findByUsername("nonexistent");

        // then
        assertThat(result).isEmpty();
        verify(userRepository).findByUsername("nonexistent");
    }

    @Test
    void whenFindById_thenReturnUser() {
        // given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // when
        Optional<User> result = userService.findById(1L);

        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(testUser);
        verify(userRepository).findById(1L);
    }

    @Test
    void whenValidateUserWithCorrectCredentials_thenReturnTrue() {
        // given
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("rawpassword", "encodedpassword")).thenReturn(true);
        testUser.setPassword("encodedpassword");

        // when
        boolean result = userService.validateUser("testuser", "rawpassword");

        // then
        assertThat(result).isTrue();
        verify(userRepository).findByUsername("testuser");
        verify(passwordEncoder).matches("rawpassword", "encodedpassword");
    }

    @Test
    void whenValidateUserWithWrongPassword_thenReturnFalse() {
        // given
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("wrongpassword", "encodedpassword")).thenReturn(false);
        testUser.setPassword("encodedpassword");

        // when
        boolean result = userService.validateUser("testuser", "wrongpassword");

        // then
        assertThat(result).isFalse();
        verify(userRepository).findByUsername("testuser");
        verify(passwordEncoder).matches("wrongpassword", "encodedpassword");
    }

    @Test
    void whenValidateUserWithNonExistingUsername_thenReturnFalse() {
        // given
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        // when
        boolean result = userService.validateUser("nonexistent", "password");

        // then
        assertThat(result).isFalse();
        verify(userRepository).findByUsername("nonexistent");
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }
}