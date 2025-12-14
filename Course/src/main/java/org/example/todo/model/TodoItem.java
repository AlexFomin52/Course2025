package com.example.todo.model;

import javax.persistence.*;

@Entity
@Table(name = "todo_items")
public class TodoItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String description;
    
    @Column(nullable = false)
    private Integer complexity; // 1-10
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "list_id")
    private TodoList todoList;
    
    public TodoItem() {}
    
    public TodoItem(String description, Integer complexity) {
        this.description = description;
        this.complexity = complexity;
    }
    
    public TodoItem(String description, Integer complexity, TodoList todoList) {
        this.description = description;
        this.complexity = complexity;
        this.todoList = todoList;
    }
    
    public TodoItem(Long id, String description, Integer complexity, TodoList todoList) {
        this.id = id;
        this.description = description;
        this.complexity = complexity;
        this.todoList = todoList;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Integer getComplexity() {
        return complexity;
    }
    
    public void setComplexity(Integer complexity) {
        this.complexity = complexity;
    }
    
    public TodoList getTodoList() {
        return todoList;
    }
    
    public void setTodoList(TodoList todoList) {
        this.todoList = todoList;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        TodoItem todoItem = (TodoItem) o;
        
        return id != null ? id.equals(todoItem.id) : todoItem.id == null;
    }
    
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
    
    @Override
    public String toString() {
        return "TodoItem{" +
                "id=" + id +
                ", description='" + description + '\'' +
                ", complexity=" + complexity +
                '}';
    }
}