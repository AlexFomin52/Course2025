package com.example.todo.repository;

import com.example.todo.model.TodoItem;
import com.example.todo.model.TodoList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TodoItemRepository extends JpaRepository<TodoItem, Long> {
    
    List<TodoItem> findByTodoListOrderByComplexityAsc(TodoList todoList);
    
    List<TodoItem> findByTodoListOrderByComplexityDesc(TodoList todoList);
    
    @Query("SELECT ti FROM TodoItem ti WHERE ti.todoList = :todoList ORDER BY ti.complexity ASC")
    List<TodoItem> findByTodoListSortedByComplexityAsc(@Param("todoList") TodoList todoList);
    
    @Query("SELECT ti FROM TodoItem ti WHERE ti.todoList = :todoList ORDER BY ti.complexity DESC")
    List<TodoItem> findByTodoListSortedByComplexityDesc(@Param("todoList") TodoList todoList);
    
    List<TodoItem> findByTodoList(TodoList todoList);
}