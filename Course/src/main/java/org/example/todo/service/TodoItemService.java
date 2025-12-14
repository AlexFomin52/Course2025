package com.example.todo.service;

import com.example.todo.model.TodoItem;
import com.example.todo.model.TodoList;
import java.util.List;
import java.util.Optional;

public interface TodoItemService {
    TodoItem createItem(TodoItem todoItem);
    Optional<TodoItem> findById(Long id);
    List<TodoItem> getItemsSortedByComplexityAsc(TodoList todoList);
    List<TodoItem> getItemsSortedByComplexityDesc(TodoList todoList);
    TodoItem updateItem(TodoItem todoItem);
    void deleteItem(Long id);
    List<TodoItem> findByTodoList(TodoList todoList);
}