package com.example.todo.repository;

import com.example.todo.model.TodoItem;
import com.example.todo.model.TodoList;
import com.example.todo.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TodoItemRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private TodoItemRepository todoItemRepository;

    @Autowired
    private TodoListRepository todoListRepository;

    @Autowired
    private UserRepository userRepository;

    private User testUser;
    private TodoList testList;

    @BeforeEach
    void setUp() {
        testUser = new User("testuser", "password123");
        entityManager.persist(testUser);
        
        testList = new TodoList("Test List", testUser);
        entityManager.persist(testList);
        entityManager.flush();
    }

    @Test
    void whenFindByTodoListOrderByComplexityAsc_thenReturnSortedItems() {
        // given
        TodoItem item1 = new TodoItem("Easy task", 1, testList);
        TodoItem item2 = new TodoItem("Hard task", 10, testList);
        TodoItem item3 = new TodoItem("Medium task", 5, testList);
        
        entityManager.persist(item1);
        entityManager.persist(item2);
        entityManager.persist(item3);
        entityManager.flush();

        // when
        List<TodoItem> items = todoItemRepository.findByTodoListOrderByComplexityAsc(testList);

        // then
        assertThat(items).hasSize(3);
        assertThat(items).extracting(TodoItem::getComplexity)
                .containsExactly(1, 5, 10);
    }

    @Test
    void whenFindByTodoListOrderByComplexityDesc_thenReturnSortedItems() {
        // given
        TodoItem item1 = new TodoItem("Easy task", 1, testList);
        TodoItem item2 = new TodoItem("Hard task", 10, testList);
        TodoItem item3 = new TodoItem("Medium task", 5, testList);
        
        entityManager.persist(item1);
        entityManager.persist(item2);
        entityManager.persist(item3);
        entityManager.flush();

        // when
        List<TodoItem> items = todoItemRepository.findByTodoListOrderByComplexityDesc(testList);

        // then
        assertThat(items).hasSize(3);
        assertThat(items).extracting(TodoItem::getComplexity)
                .containsExactly(10, 5, 1);
    }

    @Test
    void whenFindByTodoListSortedByComplexityAsc_thenReturnSortedItems() {
        // given
        TodoItem item1 = new TodoItem("Easy task", 1, testList);
        TodoItem item2 = new TodoItem("Hard task", 10, testList);
        TodoItem item3 = new TodoItem("Medium task", 5, testList);
        
        entityManager.persist(item1);
        entityManager.persist(item2);
        entityManager.persist(item3);
        entityManager.flush();

        // when
        List<TodoItem> items = todoItemRepository.findByTodoListSortedByComplexityAsc(testList);

        // then
        assertThat(items).hasSize(3);
        assertThat(items).extracting(TodoItem::getComplexity)
                .containsExactly(1, 5, 10);
    }

    @Test
    void whenFindByTodoListSortedByComplexityDesc_thenReturnSortedItems() {
        // given
        TodoItem item1 = new TodoItem("Easy task", 1, testList);
        TodoItem item2 = new TodoItem("Hard task", 10, testList);
        TodoItem item3 = new TodoItem("Medium task", 5, testList);
        
        entityManager.persist(item1);
        entityManager.persist(item2);
        entityManager.persist(item3);
        entityManager.flush();

        // when
        List<TodoItem> items = todoItemRepository.findByTodoListSortedByComplexityDesc(testList);

        // then
        assertThat(items).hasSize(3);
        assertThat(items).extracting(TodoItem::getComplexity)
                .containsExactly(10, 5, 1);
    }

    @Test
    void whenSaveTodoItem_thenItemHasIdAndList() {
        // given
        TodoItem item = new TodoItem("Test task", 5, testList);

        // when
        TodoItem saved = todoItemRepository.save(item);

        // then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getDescription()).isEqualTo("Test task");
        assertThat(saved.getComplexity()).isEqualTo(5);
        assertThat(saved.getTodoList()).isEqualTo(testList);
    }

    @Test
    void whenDeleteTodoItem_thenItemIsRemoved() {
        // given
        TodoItem item = new TodoItem("Test task", 5, testList);
        entityManager.persistAndFlush(item);

        // when
        todoItemRepository.delete(item);
        entityManager.flush();

        // then
        TodoItem found = entityManager.find(TodoItem.class, item.getId());
        assertThat(found).isNull();
    }
}