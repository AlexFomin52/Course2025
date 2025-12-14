package com.example.todo.controller;

import com.example.todo.dto.TodoItemRequest;
import com.example.todo.model.TodoItem;
import com.example.todo.model.TodoList;
import com.example.todo.model.User;
import com.example.todo.service.TodoItemService;
import com.example.todo.service.TodoListService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.Model;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoItemControllerTest {

    @Mock
    private TodoItemService todoItemService;

    @Mock
    private TodoListService todoListService;

    @Mock
    private Model model;

    @InjectMocks
    private TodoItemController todoItemController;

    private MockHttpSession session;
    private User testUser;
    private TodoList testList;
    private TodoItem testItem;

    @BeforeEach
    void setUp() {
        session = new MockHttpSession();
        testUser = new User("testuser", "password");
        testUser.setId(1L);
        
        testList = new TodoList("Test List", testUser);
        testList.setId(1L);
        
        testItem = new TodoItem("Test item", 5, testList);
        testItem.setId(1L);
    }

    @Test
    void whenAddItemWithoutUser_thenRedirectToLogin() {
        // given
        TodoItemRequest itemRequest = new TodoItemRequest("New item", 5);

        // when
        String viewName = todoItemController.addItem(1L, itemRequest, session);

        // then
        assertThat(viewName).isEqualTo("redirect:/login");
    }

    @Test
    void whenAddItemToOwnedList_thenRedirectToList() {
        // given
        session.setAttribute("user", testUser);
        TodoItemRequest itemRequest = new TodoItemRequest("New item", 5);
        when(todoListService.findById(1L)).thenReturn(Optional.of(testList));
        when(todoItemService.createItem(any(TodoItem.class))).thenReturn(testItem);

        // when
        String viewName = todoItemController.addItem(1L, itemRequest, session);

        // then
        assertThat(viewName).isEqualTo("redirect:/lists/1");
        verify(todoItemService).createItem(any(TodoItem.class));
    }

    @Test
    void whenUpdateItemWithoutUser_thenRedirectToLogin() {
        // given
        TodoItemRequest itemRequest = new TodoItemRequest("Updated item", 7);

        // when
        String viewName = todoItemController.updateItem(1L, itemRequest, session);

        // then
        assertThat(viewName).isEqualTo("redirect:/login");
    }

    @Test
    void whenUpdateOwnedItem_thenRedirectToList() {
        // given
        session.setAttribute("user", testUser);
        TodoItemRequest itemRequest = new TodoItemRequest("Updated item", 7);
        when(todoItemService.findById(1L)).thenReturn(Optional.of(testItem));
        when(todoItemService.updateItem(any(TodoItem.class))).thenReturn(testItem);

        // when
        String viewName = todoItemController.updateItem(1L, itemRequest, session);

        // then
        assertThat(viewName).isEqualTo("redirect:/lists/1");
        verify(todoItemService).updateItem(any(TodoItem.class));
    }

    @Test
    void whenDeleteItemWithoutUser_thenRedirectToLogin() {
        // when
        String viewName = todoItemController.deleteItem(1L, session);

        // then
        assertThat(viewName).isEqualTo("redirect:/login");
    }

    @Test
    void whenDeleteOwnedItem_thenRedirectToList() {
        // given
        session.setAttribute("user", testUser);
        when(todoItemService.findById(1L)).thenReturn(Optional.of(testItem));

        // when
        String viewName = todoItemController.deleteItem(1L, session);

        // then
        assertThat(viewName).isEqualTo("redirect:/lists/1");
        verify(todoItemService).deleteItem(1L);
    }

    @Test
    void whenEditItemPageWithoutUser_thenRedirectToLogin() {
        // when
        String viewName = todoItemController.editItemPage(1L, session, model);

        // then
        assertThat(viewName).isEqualTo("redirect:/login");
    }

    @Test
    void whenEditItemPageWithUser_thenReturnEditItemView() {
        // given
        session.setAttribute("user", testUser);
        when(todoItemService.findById(1L)).thenReturn(Optional.of(testItem));

        // when
        String viewName = todoItemController.editItemPage(1L, session, model);

        // then
        assertThat(viewName).isEqualTo("edit-item");
        verify(model).addAttribute("item", testItem);
        verify(model).addAttribute("list", testList);
    }

    @Test
    void whenEditItemPageForNotOwnedItem_thenRedirectToList() {
        // given
        session.setAttribute("user", testUser);
        User otherUser = new User("otheruser", "password");
        TodoList otherList = new TodoList("Other List", otherUser);
        testItem.setTodoList(otherList);
        
        when(todoItemService.findById(1L)).thenReturn(Optional.of(testItem));

        // when
        String viewName = todoItemController.editItemPage(1L, session, model);

        // then
        assertThat(viewName).isEqualTo("redirect:/lists/1");
        verify(model, never()).addAttribute(eq("item"), any(TodoItem.class));
    }
}