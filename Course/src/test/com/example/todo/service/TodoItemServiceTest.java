package com.example.todo.service;

import com.example.todo.model.TodoItem;
import com.example.todo.model.TodoList;
import com.example.todo.model.User;
import com.example.todo.repository.TodoItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoItemServiceTest {

    @Mock
    private TodoItemRepository todoItemRepository;

    @InjectMocks
    private TodoItemServiceImpl todoItemService;

    private TodoList testList;
    private TodoItem testItem;

    @BeforeEach
    void setUp() {
        User testUser = new User("testuser", "password");
        testList = new TodoList("Test List", testUser);
        testList.setId(1L);
        
        testItem = new TodoItem("Test item", 5, testList);
        testItem.setId(1L);
    }

    @Test
    void whenCreateValidItem_thenItemIsSaved() {
        // given
        when(todoItemRepository.save(any(TodoItem.class))).thenReturn(testItem);

        // when
        TodoItem result = todoItemService.createItem(testItem);

        // then
        assertThat(result).isEqualTo(testItem);
        verify(todoItemRepository).save(testItem);
    }

    @Test
    void whenCreateItemWithComplexityBelow1_thenThrowException() {
        // given
        TodoItem invalidItem = new TodoItem("Invalid item", 0, testList);

        // when & then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> todoItemService.createItem(invalidItem));
        
        assertThat(exception.getMessage()).isEqualTo("Complexity must be between 1 and 10");
        verify(todoItemRepository, never()).save(any(TodoItem.class));
    }

    @Test
    void whenCreateItemWithComplexityAbove10_thenThrowException() {
        // given
        TodoItem invalidItem = new TodoItem("Invalid item", 11, testList);

        // when & then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> todoItemService.createItem(invalidItem));
        
        assertThat(exception.getMessage()).isEqualTo("Complexity must be between 1 and 10");
        verify(todoItemRepository, never()).save(any(TodoItem.class));
    }

    @Test
    void whenFindById_thenReturnItem() {
        // given
        when(todoItemRepository.findById(1L)).thenReturn(Optional.of(testItem));

        // when
        Optional<TodoItem> result = todoItemService.findById(1L);

        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(testItem);
        verify(todoItemRepository).findById(1L);
    }

    @Test
    void whenGetItemsSortedByComplexityAsc_thenReturnSortedItems() {
        // given
        List<TodoItem> expectedItems = Arrays.asList(testItem);
        when(todoItemRepository.findByTodoListSortedByComplexityAsc(testList)).thenReturn(expectedItems);

        // when
        List<TodoItem> result = todoItemService.getItemsSortedByComplexityAsc(testList);

        // then
        assertThat(result).isEqualTo(expectedItems);
        verify(todoItemRepository).findByTodoListSortedByComplexityAsc(testList);
    }

    @Test
    void whenGetItemsSortedByComplexityDesc_thenReturnSortedItems() {
        // given
        List<TodoItem> expectedItems = Arrays.asList(testItem);
        when(todoItemRepository.findByTodoListSortedByComplexityDesc(testList)).thenReturn(expectedItems);

        // when
        List<TodoItem> result = todoItemService.getItemsSortedByComplexityDesc(testList);

        // then
        assertThat(result).isEqualTo(expectedItems);
        verify(todoItemRepository).findByTodoListSortedByComplexityDesc(testList);
    }

    @Test
    void whenUpdateValidItem_thenItemIsSaved() {
        // given
        when(todoItemRepository.save(testItem)).thenReturn(testItem);

        // when
        TodoItem result = todoItemService.updateItem(testItem);

        // then
        assertThat(result).isEqualTo(testItem);
        verify(todoItemRepository).save(testItem);
    }

    @Test
    void whenUpdateItemWithInvalidComplexity_thenThrowException() {
        // given
        testItem.setComplexity(0);

        // when & then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> todoItemService.updateItem(testItem));
        
        assertThat(exception.getMessage()).isEqualTo("Complexity must be between 1 and 10");
        verify(todoItemRepository, never()).save(any(TodoItem.class));
    }

    @Test
    void whenDeleteItem_thenItemIsDeleted() {
        // when
        todoItemService.deleteItem(1L);

        // then
        verify(todoItemRepository).deleteById(1L);
    }

    @Test
    void whenFindByTodoList_thenReturnItems() {
        // given
        List<TodoItem> expectedItems = Arrays.asList(testItem);
        when(todoItemRepository.findByTodoListOrderByComplexityAsc(testList)).thenReturn(expectedItems);

        // when
        List<TodoItem> result = todoItemService.findByTodoList(testList);

        // then
        assertThat(result).isEqualTo(expectedItems);
        verify(todoItemRepository).findByTodoListOrderByComplexityAsc(testList);
    }
}