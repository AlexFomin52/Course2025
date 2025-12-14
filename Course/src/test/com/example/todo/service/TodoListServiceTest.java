package com.example.todo.service;

import com.example.todo.model.TodoList;
import com.example.todo.model.User;
import com.example.todo.repository.TodoListRepository;
import com.example.todo.repository.UserRepository;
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

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoListServiceTest {

    @Mock
    private TodoListRepository todoListRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TodoListServiceImpl todoListService;

    private User testUser;
    private User otherUser;
    private TodoList testList;

    @BeforeEach
    void setUp() {
        testUser = new User("testuser", "password");
        testUser.setId(1L);
        
        otherUser = new User("otheruser", "password");
        otherUser.setId(2L);
        
        testList = new TodoList("Test List", testUser);
        testList.setId(1L);
    }

    @Test
    void whenCreateList_thenListIsSavedWithOwner() {
        // given
        when(todoListRepository.save(any(TodoList.class))).thenReturn(testList);

        // when
        TodoList result = todoListService.createList(testList, testUser);

        // then
        assertThat(result).isEqualTo(testList);
        assertThat(result.getOwner()).isEqualTo(testUser);
        verify(todoListRepository).save(testList);
    }

    @Test
    void whenFindById_thenReturnList() {
        // given
        when(todoListRepository.findById(1L)).thenReturn(Optional.of(testList));

        // when
        Optional<TodoList> result = todoListService.findById(1L);

        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(testList);
        verify(todoListRepository).findById(1L);
    }

    @Test
    void whenGetAccessibleLists_thenReturnOwnedAndSharedLists() {
        // given
        Pageable pageable = PageRequest.of(0, 10);
        Page<TodoList> expectedPage = new PageImpl<>(Arrays.asList(testList));
        when(todoListRepository.findAccessibleLists(testUser, pageable)).thenReturn(expectedPage);

        // when
        Page<TodoList> result = todoListService.getAccessibleLists(testUser, pageable);

        // then
        assertThat(result).isEqualTo(expectedPage);
        verify(todoListRepository).findAccessibleLists(testUser, pageable);
    }

    @Test
    void whenGetRootLists_thenReturnRootLists() {
        // given
        List<TodoList> expectedLists = Arrays.asList(testList);
        when(todoListRepository.findRootListsByOwner(testUser)).thenReturn(expectedLists);

        // when
        List<TodoList> result = todoListService.getRootLists(testUser);

        // then
        assertThat(result).isEqualTo(expectedLists);
        verify(todoListRepository).findRootListsByOwner(testUser);
    }

    @Test
    void whenUpdateList_thenListIsSaved() {
        // given
        when(todoListRepository.save(testList)).thenReturn(testList);

        // when
        TodoList result = todoListService.updateList(testList);

        // then
        assertThat(result).isEqualTo(testList);
        verify(todoListRepository).save(testList);
    }

    @Test
    void whenDeleteOwnedList_thenListIsDeleted() {
        // given
        when(todoListRepository.findById(1L)).thenReturn(Optional.of(testList));

        // when
        todoListService.deleteList(1L, testUser);

        // then
        verify(todoListRepository).delete(testList);
    }

    @Test
    void whenDeleteNotOwnedList_thenThrowSecurityException() {
        // given
        when(todoListRepository.findById(1L)).thenReturn(Optional.of(testList));

        // when & then
        SecurityException exception = assertThrows(SecurityException.class,
            () -> todoListService.deleteList(1L, otherUser));
        
        assertThat(exception.getMessage()).isEqualTo("You can only delete your own lists");
        verify(todoListRepository, never()).delete(any(TodoList.class));
    }

    @Test
    void whenShareListWithUser_thenUserIsAddedToSharedUsers() {
        // given
        when(todoListRepository.findById(1L)).thenReturn(Optional.of(testList));
        when(userRepository.findByUsername("otheruser")).thenReturn(Optional.of(otherUser));

        // when
        todoListService.shareListWithUser(1L, "otheruser", testUser);

        // then
        assertThat(testList.getSharedUsers()).contains(otherUser);
        verify(todoListRepository).save(testList);
    }

    @Test
    void whenShareListNotOwned_thenThrowSecurityException() {
        // given
        when(todoListRepository.findById(1L)).thenReturn(Optional.of(testList));

        // when & then
        SecurityException exception = assertThrows(SecurityException.class,
            () -> todoListService.shareListWithUser(1L, "otheruser", otherUser));
        
        assertThat(exception.getMessage()).isEqualTo("Only owner can share the list");
        verify(todoListRepository, never()).save(any(TodoList.class));
    }

    @Test
    void whenShareWithNonExistingUser_thenThrowException() {
        // given
        when(todoListRepository.findById(1L)).thenReturn(Optional.of(testList));
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        // when & then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> todoListService.shareListWithUser(1L, "nonexistent", testUser));
        
        assertThat(exception.getMessage()).isEqualTo("User not found");
        verify(todoListRepository, never()).save(any(TodoList.class));
    }

    @Test
    void whenAddSubListToOwnedList_thenSubListIsSaved() {
        // given
        TodoList parentList = new TodoList("Parent List", testUser);
        parentList.setId(1L);
        TodoList subList = new TodoList("Sub List", testUser);
        
        when(todoListRepository.save(any(TodoList.class))).thenReturn(subList);

        // when
        TodoList result = todoListService.addSubList(parentList, subList, testUser);

        // then
        assertThat(result.getParentList()).isEqualTo(parentList);
        assertThat(result.getOwner()).isEqualTo(testUser);
        verify(todoListRepository).save(subList);
    }

    @Test
    void whenAddSubListToNotOwnedList_thenThrowSecurityException() {
        // given
        TodoList parentList = new TodoList("Parent List", otherUser);
        TodoList subList = new TodoList("Sub List", testUser);

        // when & then
        SecurityException exception = assertThrows(SecurityException.class,
            () -> todoListService.addSubList(parentList, subList, testUser));
        
        assertThat(exception.getMessage()).isEqualTo("You can only add sublists to your own lists");
        verify(todoListRepository, never()).save(any(TodoList.class));
    }
}