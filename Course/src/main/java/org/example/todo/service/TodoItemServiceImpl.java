 
package com.example.todo.service;

import com.example.todo.model.TodoItem;
import com.example.todo.model.TodoList;
import com.example.todo.repository.TodoItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TodoItemServiceImpl implements TodoItemService {
    
    @Autowired
    private TodoItemRepository todoItemRepository;
    
    @Override
    public TodoItem createItem(TodoItem todoItem) {
        if (todoItem.getComplexity() < 1 || todoItem.getComplexity() > 10) {
            throw new IllegalArgumentException("Complexity must be between 1 and 10");
        }
        return todoItemRepository.save(todoItem);
    }
    
    @Override
    public Optional<TodoItem> findById(Long id) {
        return todoItemRepository.findById(id);
    }
    
    @Override
    public List<TodoItem> getItemsSortedByComplexityAsc(TodoList todoList) {
        return todoItemRepository.findByTodoListSortedByComplexityAsc(todoList);
    }
    
    @Override
    public List<TodoItem> getItemsSortedByComplexityDesc(TodoList todoList) {
        return todoItemRepository.findByTodoListSortedByComplexityDesc(todoList);
    }
    
    @Override
    public TodoItem updateItem(TodoItem todoItem) {
        if (todoItem.getComplexity() < 1 || todoItem.getComplexity() > 10) {
            throw new IllegalArgumentException("Complexity must be between 1 and 10");
        }
        return todoItemRepository.save(todoItem);
    }
    
    @Override
    public void deleteItem(Long id) {
        todoItemRepository.deleteById(id);
    }
    
    @Override
    public List<TodoItem> findByTodoList(TodoList todoList) {
        return todoItemRepository.findByTodoListOrderByComplexityAsc(todoList);
    }
}