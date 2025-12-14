package com.example.todo.repository;

import com.example.todo.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    @Test
    void whenFindByUsername_thenReturnUser() {
        // given
        User user = new User("testuser", "password123");
        entityManager.persistAndFlush(user);

        // when
        Optional<User> found = userRepository.findByUsername(user.getUsername());

        // then
        assertThat(found).isPresent();
        assertThat(found.get().getUsername()).isEqualTo(user.getUsername());
    }

    @Test
    void whenFindByNonExistingUsername_thenReturnEmpty() {
        // when
        Optional<User> found = userRepository.findByUsername("nonexistent");

        // then
        assertThat(found).isEmpty();
    }

    @Test
    void whenExistsByUsername_thenReturnTrue() {
        // given
        User user = new User("existinguser", "password123");
        entityManager.persistAndFlush(user);

        // when
        boolean exists = userRepository.existsByUsername("existinguser");

        // then
        assertThat(exists).isTrue();
    }

    @Test
    void whenExistsByNonExistingUsername_thenReturnFalse() {
        // when
        boolean exists = userRepository.existsByUsername("nonexistent");

        // then
        assertThat(exists).isFalse();
    }

    @Test
    void whenSaveUserWithDuplicateUsername_thenThrowException() {
        // given
        User user1 = new User("duplicateuser", "password123");
        entityManager.persistAndFlush(user1);

        User user2 = new User("duplicateuser", "password456");

        // when & then
        assertThrows(DataIntegrityViolationException.class, () -> {
            userRepository.saveAndFlush(user2);
        });
    }

    @Test
    void whenSaveUser_thenUserHasId() {
        // given
        User user = new User("newuser", "password123");

        // when
        User saved = userRepository.save(user);

        // then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getUsername()).isEqualTo("newuser");
    }
}