package com.example.todo.repository;

import com.example.todo.model.TodoList;
import com.example.todo.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TodoListRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private TodoListRepository todoListRepository;

    @Autowired
    private UserRepository userRepository;

    private User testUser;
    private User otherUser;

    @BeforeEach
    void setUp() {
        testUser = new User("testuser", "password123");
        otherUser = new User("otheruser", "password456");
        entityManager.persist(testUser);
        entityManager.persist(otherUser);
        entityManager.flush();
    }

    @Test
    void whenFindByOwner_thenReturnLists() {
        // given
        TodoList list1 = new TodoList("List 1", testUser);
        TodoList list2 = new TodoList("List 2", testUser);
        entityManager.persist(list1);
        entityManager.persist(list2);
        entityManager.flush();

        // when
        Pageable pageable = PageRequest.of(0, 10);
        Page<TodoList> found = todoListRepository.findByOwner(testUser, pageable);

        // then
        assertThat(found.getContent()).hasSize(2);
        assertThat(found.getContent()).extracting(TodoList::getName)
                .containsExactlyInAnyOrder("List 1", "List 2");
    }

    @Test
    void whenFindAccessibleLists_thenReturnOwnedAndSharedLists() {
        // given
        TodoList ownedList = new TodoList("Owned List", testUser);
        TodoList sharedList = new TodoList("Shared List", otherUser);
        
        sharedList.getSharedUsers().add(testUser);
        
        entityManager.persist(ownedList);
        entityManager.persist(sharedList);
        entityManager.flush();

        // when
        Pageable pageable = PageRequest.of(0, 10);
        Page<TodoList> accessible = todoListRepository.findAccessibleLists(testUser, pageable);

        // then
        assertThat(accessible.getContent()).hasSize(2);
        assertThat(accessible.getContent()).extracting(TodoList::getName)
                .containsExactlyInAnyOrder("Owned List", "Shared List");
    }

    @Test
    void whenFindRootListsByOwner_thenReturnRootLists() {
        // given
        TodoList rootList = new TodoList("Root List", testUser);
        TodoList parentList = new TodoList("Parent List", testUser);
        TodoList subList = new TodoList("Sub List", testUser);
        
        subList.setParentList(parentList);
        
        entityManager.persist(rootList);
        entityManager.persist(parentList);
        entityManager.persist(subList);
        entityManager.flush();

        // when
        List<TodoList> rootLists = todoListRepository.findRootListsByOwner(testUser);

        // then
        assertThat(rootLists).hasSize(2); // Root List and Parent List
        assertThat(rootLists).extracting(TodoList::getName)
                .containsExactlyInAnyOrder("Root List", "Parent List");
    }

    @Test
    void whenFindByParentList_thenReturnSubLists() {
        // given
        TodoList parentList = new TodoList("Parent List", testUser);
        TodoList subList1 = new TodoList("Sub List 1", testUser);
        TodoList subList2 = new TodoList("Sub List 2", testUser);
        
        subList1.setParentList(parentList);
        subList2.setParentList(parentList);
        
        entityManager.persist(parentList);
        entityManager.persist(subList1);
        entityManager.persist(subList2);
        entityManager.flush();

        // when
        List<TodoList> subLists = todoListRepository.findByParentList(parentList);

        // then
        assertThat(subLists).hasSize(2);
        assertThat(subLists).extracting(TodoList::getName)
                .containsExactlyInAnyOrder("Sub List 1", "Sub List 2");
    }

    @Test
    void whenSaveTodoList_thenListHasIdAndOwner() {
        // given
        TodoList list = new TodoList("Test List", testUser);

        // when
        TodoList saved = todoListRepository.save(list);

        // then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("Test List");
        assertThat(saved.getOwner()).isEqualTo(testUser);
    }
}