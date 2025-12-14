package com.example.todo.service;

import com.example.todo.model.TodoList;
import com.example.todo.model.TodoItem;
import com.example.todo.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;


public interface TodoListService {
    TodoList createList(TodoList todoList, User owner);
    Optional<TodoList> findById(Long id);
    Page<TodoList> getAccessibleLists(User user, Pageable pageable);
    List<TodoList> getRootLists(User user);
    TodoList updateList(TodoList todoList);
    void deleteList(Long id, User user);
    void shareListWithUser(Long listId, String username, User owner);
    List<TodoList> getSubLists(TodoList parentList);
    TodoList addSubList(TodoList parentList, TodoList subList, User user);
    List<TodoItem> getAllItemsFromListWithSubLists(Long listId);
    List<TodoList> getSubListsWithItems(Long parentListId);
    List<TodoList> getSubListsTree(Long listId);
    TodoList getListWithAllItemsAndSubLists(Long listId);
}