package com.example.todo.controller;

import com.example.todo.dto.ShareRequest;
import com.example.todo.model.TodoItem;
import com.example.todo.model.TodoList;
import com.example.todo.model.User;
import com.example.todo.service.TodoListService;
import com.example.todo.service.TodoItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;

@Controller
@RequestMapping("/lists")
public class TodoListController {

    @Autowired
    private TodoListService todoListService;

    @Autowired
    private TodoItemService todoItemService;

    @GetMapping
    public String getLists(HttpSession session,
                           Model model,
                           @RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "10") int size) {

        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        Pageable pageable = PageRequest.of(page, size);
        Page<TodoList> lists = todoListService.getAccessibleLists(user, pageable);

        model.addAttribute("lists", lists);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", lists.getTotalPages());

        return "lists";
    }

    @PostMapping
    public String createList(@RequestParam String name, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        TodoList list = new TodoList();
        list.setName(name);
        todoListService.createList(list, user);

        return "redirect:/lists";
    }
    @GetMapping("/{id}")
    public String getList(@PathVariable Long id,
                          HttpSession session,
                          Model model,
                          @RequestParam(defaultValue = "none") String sort,
                          @RequestParam(defaultValue = "false") boolean showAll) {

        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        Optional<TodoList> list = todoListService.findById(id);
        if (!list.isPresent()) {
            return "redirect:/lists";
        }

        if (!list.get().getOwner().equals(user) &&
                !list.get().getSharedUsers().contains(user)) {
            return "redirect:/lists";
        }

        List<TodoItem> items;
        if ("asc".equals(sort)) {
            items = todoItemService.getItemsSortedByComplexityAsc(list.get());
        } else if ("desc".equals(sort)) {
            items = todoItemService.getItemsSortedByComplexityDesc(list.get());
        } else {
            items = list.get().getItems();
        }
        List<TodoList> subListsWithItems = todoListService.getSubListsWithItems(id);


        model.addAttribute("showAll", showAll);
        model.addAttribute("list", list.get());
        model.addAttribute("items", items);
        model.addAttribute("subLists", subListsWithItems);
        model.addAttribute("rootLists", todoListService.getRootLists(user));

        return "list-detail";
    }


    @PostMapping("/{id}/items")
    public String addItem(@PathVariable Long id,
                          @RequestParam String description,
                          @RequestParam int complexity,
                          HttpSession session) {

        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        Optional<TodoList> list = todoListService.findById(id);
        if (!list.isPresent()) {
            return "redirect:/lists";
        }

        // Check edit access
        if (!list.get().getOwner().equals(user)) {
            return "redirect:/lists/" + id;
        }

        TodoItem item = new TodoItem();
        item.setDescription(description);
        item.setComplexity(complexity);
        item.setTodoList(list.get());

        todoItemService.createItem(item);

        return "redirect:/lists/" + id;
    }

    @PostMapping("/{id}/share")
    public String shareList(@PathVariable Long id,
                            @ModelAttribute ShareRequest shareRequest,
                            HttpSession session) {

        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        todoListService.shareListWithUser(id, shareRequest.getUsername(), user);

        return "redirect:/lists/" + id;
    }

    @PostMapping("/{id}/nest")
    public String nestList(@PathVariable Long id,
                           @RequestParam Long parentListId,
                           HttpSession session) {

        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        Optional<TodoList> listToNest = todoListService.findById(id);
        Optional<TodoList> parentList = todoListService.findById(parentListId);

        if (listToNest.isPresent() && parentList.isPresent()) {
            todoListService.addSubList(parentList.get(), listToNest.get(), user);
        }

        return "redirect:/lists";
    }
    @PostMapping("/create-sublist")
    public String createSubList(@RequestParam String name,
                                @RequestParam(required = false) Long parentListId,
                                HttpSession session) {

        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        TodoList subList = new TodoList();
        subList.setName(name);
        subList.setOwner(user);

        if (parentListId != null) {
            Optional<TodoList> parentList = todoListService.findById(parentListId);
            if (parentList.isPresent()) {
                todoListService.addSubList(parentList.get(), subList, user);
                return "redirect:/lists/" + parentListId;
            }
        }

        todoListService.createList(subList, user);
        return "redirect:/lists";
    }

    @GetMapping("/{id}/all-items")
    public String getAllItems(@PathVariable Long id,
                              HttpSession session,
                              Model model) {

        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        Optional<TodoList> list = todoListService.findById(id);
        if (!list.isPresent()) {
            return "redirect:/lists";
        }

        if (!list.get().getOwner().equals(user) &&
                !list.get().getSharedUsers().contains(user)) {
            return "redirect:/lists";
        }

        List<TodoItem> allItems = todoListService.getAllItemsFromListWithSubLists(id);

        model.addAttribute("list", list.get());
        model.addAttribute("allItems", allItems);
        model.addAttribute("showAll", true);

        return "list-all-items";
    }
}