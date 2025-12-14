package com.example.todo.dto;

public class TodoItemRequest {
    private String description;
    private Integer complexity;
    
    public TodoItemRequest() {}
    
    public TodoItemRequest(String description, Integer complexity) {
        this.description = description;
        this.complexity = complexity;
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
    
    @Override
    public String toString() {
        return "TodoItemRequest{" +
                "description='" + description + '\'' +
                ", complexity=" + complexity +
                '}';
    }
}