package com.example.todo.controller;

import com.example.todo.dto.ShareRequest;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.Model;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoListControllerTest {

    @Mock
    private TodoListService todoListService;

    @Mock
    private TodoItemService todoItemService;

    @Mock
    private Model model;

    @InjectMocks
    private TodoListController todoListController;

    private MockHttpSession session;
    private User testUser;
    private TodoList testList;

    @BeforeEach
    void setUp() {
        session = new MockHttpSession();
        testUser = new User("testuser", "password");
        testUser.setId(1L);
        
        testList = new TodoList("Test List", testUser);
        testList.setId(1L);
    }

    @Test
    void whenGetListsWithoutUser_thenRedirectToLogin() {
        // when
        String viewName = todoListController.getLists(session, model, 0, 10);

        // then
        assertThat(viewName).isEqualTo("redirect:/login");
    }

    @Test
    void whenGetListsWithUser_thenReturnListsView() {
        // given
        session.setAttribute("user", testUser);
        Page<TodoList> expectedPage = new PageImpl<>(Arrays.asList(testList));
        when(todoListService.getAccessibleLists(eq(testUser), any(Pageable.class))).thenReturn(expectedPage);

        // when
        String viewName = todoListController.getLists(session, model, 0, 10);

        // then
        assertThat(viewName).isEqualTo("lists");
        verify(model).addAttribute("lists", expectedPage);
        verify(model).addAttribute("currentPage", 0);
        verify(model).addAttribute("totalPages", 1);
    }

    @Test
    void whenCreateListWithoutUser_thenRedirectToLogin() {
        // when
        String viewName = todoListController.createList("New List", session);

        // then
        assertThat(viewName).isEqualTo("redirect:/login");
    }

    @Test
    void whenCreateListWithUser_thenRedirectToLists() {
        // given
        session.setAttribute("user", testUser);
        when(todoListService.createList(any(TodoList.class), eq(testUser))).thenReturn(testList);

        // when
        String viewName = todoListController.createList("New List", session);

        // then
        assertThat(viewName).isEqualTo("redirect:/lists");
        verify(todoListService).createList(any(TodoList.class), eq(testUser));
    }

    @Test
    void whenGetListWithoutUser_thenRedirectToLogin() {
        // when
        String viewName = todoListController.getList(1L, session, model, "none");

        // then
        assertThat(viewName).isEqualTo("redirect:/login");
    }

    @Test
    void whenGetListWithUserAndAccess_thenReturnListDetailView() {
        // given
        session.setAttribute("user", testUser);
        when(todoListService.findById(1L)).thenReturn(Optional.of(testList));
        when(todoItemService.getItemsSortedByComplexityAsc(testList)).thenReturn(Collections.emptyList());
        when(todoListService.getRootLists(testUser)).thenReturn(Collections.emptyList());

        // when
        String viewName = todoListController.getList(1L, session, model, "none");

        // then
        assertThat(viewName).isEqualTo("list-detail");
        verify(model).addAttribute("list", testList);
        verify(model).addAttribute("items", Collections.emptyList());
        verify(model).addAttribute("rootLists", Collections.emptyList());
    }

    @Test
    void whenGetListWithSortAsc_thenReturnSortedItems() {
        // given
        session.setAttribute("user", testUser);
        TodoItem item = new TodoItem("Test item", 5, testList);
        when(todoListService.findById(1L)).thenReturn(Optional.of(testList));
        when(todoItemService.getItemsSortedByComplexityAsc(testList)).thenReturn(Arrays.asList(item));
        when(todoListService.getRootLists(testUser)).thenReturn(Collections.emptyList());

        // when
        String viewName = todoListController.getList(1L, session, model, "asc");

        // then
        assertThat(viewName).isEqualTo("list-detail");
        verify(todoItemService).getItemsSortedByComplexityAsc(testList);
        verify(model).addAttribute("items", Arrays.asList(item));
    }

    @Test
    void whenAddItemWithoutUser_thenRedirectToLogin() {
        // when
        String viewName = todoListController.addItem(1L, "New item", 5, session);

        // then
        assertThat(viewName).isEqualTo("redirect:/login");
    }

    @Test
    void whenAddItemToOwnedList_thenRedirectToList() {
        // given
        session.setAttribute("user", testUser);
        when(todoListService.findById(1L)).thenReturn(Optional.of(testList));
        when(todoItemService.createItem(any(TodoItem.class))).thenReturn(new TodoItem());

        // when
        String viewName = todoListController.addItem(1L, "New item", 5, session);

        // then
        assertThat(viewName).isEqualTo("redirect:/lists/1");
        verify(todoItemService).createItem(any(TodoItem.class));
    }

    @Test
    void whenShareListWithoutUser_thenRedirectToLogin() {
        // given
        ShareRequest shareRequest = new ShareRequest("otheruser");

        // when
        String viewName = todoListController.shareList(1L, shareRequest, session);

        // then
        assertThat(viewName).isEqualTo("redirect:/login");
    }

    @Test
    void whenShareListWithUser_thenRedirectToList() {
        // given
        session.setAttribute("user", testUser);
        ShareRequest shareRequest = new ShareRequest("otheruser");

        // when
        String viewName = todoListController.shareList(1L, shareRequest, session);

        // then
        assertThat(viewName).isEqualTo("redirect:/lists/1");
        verify(todoListService).shareListWithUser(1L, "otheruser", testUser);
    }

    @Test
    void whenNestListWithoutUser_thenRedirectToLogin() {
        // when
        String viewName = todoListController.nestList(1L, 2L, session);

        // then
        assertThat(viewName).isEqualTo("redirect:/login");
    }

    @Test
    void whenNestListWithUser_thenRedirectToLists() {
        // given
        session.setAttribute("user", testUser);
        when(todoListService.findById(1L)).thenReturn(Optional.of(testList));
        when(todoListService.findById(2L)).thenReturn(Optional.of(new TodoList("Parent", testUser)));

        // when
        String viewName = todoListController.nestList(1L, 2L, session);

        // then
        assertThat(viewName).isEqualTo("redirect:/lists");
        verify(todoListService).addSubList(any(TodoList.class), any(TodoList.class), eq(testUser));
    }
}