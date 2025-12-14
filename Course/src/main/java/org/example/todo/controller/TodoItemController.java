package com.example.todo.controller;

import com.example.todo.dto.TodoItemRequest;
import com.example.todo.model.TodoItem;
import com.example.todo.model.TodoList;
import com.example.todo.model.User;
import com.example.todo.service.TodoItemService;
import com.example.todo.service.TodoListService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpSession;
import java.util.Optional;

@Controller
@RequestMapping("/items")
public class TodoItemController {
    
    @Autowired
    private TodoItemService todoItemService;
    
    @Autowired
    private TodoListService todoListService;
    
    @PostMapping("/{listId}")
    public String addItem(@PathVariable Long listId,
                         @ModelAttribute TodoItemRequest itemRequest,
                         HttpSession session) {
        
        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/";
        
        Optional<TodoList> list = todoListService.findById(listId);
        if (!list.isPresent()) {
            return "redirect:/lists";
        }
        
        // Check edit access
        if (!list.get().getOwner().equals(user)) {
            return "redirect:/lists/" + listId;
        }
        
        TodoItem item = new TodoItem();
        item.setDescription(itemRequest.getDescription());
        item.setComplexity(itemRequest.getComplexity());
        item.setTodoList(list.get());
        
        todoItemService.createItem(item);
        
        return "redirect:/lists/" + listId;
    }
    
    @PostMapping("/{id}/edit")
    public String updateItem(@PathVariable Long id,
                            @ModelAttribute TodoItemRequest itemRequest,
                            HttpSession session) {
        
        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/";
        
        Optional<TodoItem> itemOpt = todoItemService.findById(id);
        if (!itemOpt.isPresent()) {
            return "redirect:/lists";
        }
        
        TodoItem item = itemOpt.get();
        TodoList list = item.getTodoList();
        
        // Check edit access
        if (!list.getOwner().equals(user)) {
            return "redirect:/lists/" + list.getId();
        }
        
        item.setDescription(itemRequest.getDescription());
        item.setComplexity(itemRequest.getComplexity());
        todoItemService.updateItem(item);
        
        return "redirect:/lists/" + list.getId();
    }
    
    @PostMapping("/{id}/delete")
    public String deleteItem(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/";
        
        Optional<TodoItem> itemOpt = todoItemService.findById(id);
        if (!itemOpt.isPresent()) {
            return "redirect:/lists";
        }
        
        TodoItem item = itemOpt.get();
        TodoList list = item.getTodoList();
        
        // Check edit access
        if (!list.getOwner().equals(user)) {
            return "redirect:/lists/" + list.getId();
        }
        
        todoItemService.deleteItem(id);
        
        return "redirect:/lists/" + list.getId();
    }
    
    @GetMapping("/{id}/edit")
    public String editItemPage(@PathVariable Long id, HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/";
        
        Optional<TodoItem> itemOpt = todoItemService.findById(id);
        if (!itemOpt.isPresent()) {
            return "redirect:/lists";
        }
        
        TodoItem item = itemOpt.get();
        TodoList list = item.getTodoList();
        
        if (!list.getOwner().equals(user)) {
            return "redirect:/lists/" + list.getId();
        }
        
        model.addAttribute("item", item);
        model.addAttribute("list", list);
        
        return "edit-item";
    }
}
