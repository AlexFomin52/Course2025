// TodoListServiceImpl.java
package com.example.todo.service;

import com.example.todo.model.TodoItem;
import com.example.todo.model.TodoList;
import com.example.todo.model.User;
import com.example.todo.repository.TodoListRepository;
import com.example.todo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;

@Service
@Transactional
public class TodoListServiceImpl implements TodoListService {

    @Autowired
    private TodoListRepository todoListRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public TodoList createList(TodoList todoList, User owner) {
        todoList.setOwner(owner);
        return todoListRepository.save(todoList);
    }

    @Override
    public Optional<TodoList> findById(Long id) {
        return todoListRepository.findById(id);
    }

    @Override
    public Page<TodoList> getAccessibleLists(User user, Pageable pageable) {
        return todoListRepository.findAccessibleLists(user, pageable);
    }

    @Override
    public List<TodoList> getRootLists(User user) {
        return todoListRepository.findRootListsByOwner(user);
    }

    @Override
    public TodoList updateList(TodoList todoList) {
        return todoListRepository.save(todoList);
    }

    @Override
    public void deleteList(Long id, User user) {
        TodoList list = todoListRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("List not found"));

        if (!list.getOwner().equals(user)) {
            throw new SecurityException("You can only delete your own lists");
        }

        todoListRepository.delete(list);
    }

    @Override
    public void shareListWithUser(Long listId, String username, User owner) {
        TodoList list = todoListRepository.findById(listId)
                .orElseThrow(() -> new IllegalArgumentException("List not found"));

        if (!list.getOwner().equals(owner)) {
            throw new SecurityException("Only owner can share the list");
        }

        User userToShare = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        list.getSharedUsers().add(userToShare);
        todoListRepository.save(list);
    }

    @Override
    public List<TodoList> getSubLists(TodoList parentList) {
        return todoListRepository.findByParentList(parentList);
    }

    @Override
    public TodoList addSubList(TodoList parentList, TodoList subList, User user) {
        if (!parentList.getOwner().equals(user)) {
            throw new SecurityException("You can only add sublists to your own lists");
        }

        subList.setOwner(user);
        subList.setParentList(parentList);
        return todoListRepository.save(subList);
    }
    @Override
    public List<TodoItem> getAllItemsFromListWithSubLists(Long listId) {
        Optional<TodoList> listOpt = todoListRepository.findById(listId);
        if (!listOpt.isPresent()) {
            return new ArrayList<>();
        }

        TodoList list = listOpt.get();
        return getAllItemsRecursive(list);
    }

    private List<TodoItem> getAllItemsRecursive(TodoList list) {
        List<TodoItem> allItems = new ArrayList<>(list.getItems());

        // Рекурсивно добавляем элементы из подсписков
        for (TodoList subList : list.getSubLists()) {
            allItems.addAll(getAllItemsRecursive(subList));
        }

        return allItems;
    }

    @Override
    public List<TodoList> getSubListsWithItems(Long parentListId) {
        Optional<TodoList> parentList = todoListRepository.findById(parentListId);
        if (!parentList.isPresent()) {
            return new ArrayList<>();
        }

        List<TodoList> subListsWithItems = new ArrayList<>();
        for (TodoList subList : parentList.get().getSubLists()) {
            // Загружаем элементы для каждого подсписка
            subList.getItems().size(); // Инициируем ленивую загрузку
            subListsWithItems.add(subList);
        }

        return subListsWithItems;
    }

    @Override
    public List<TodoList> getSubListsTree(Long listId) {
        Optional<TodoList> listOpt = todoListRepository.findById(listId);
        if (!listOpt.isPresent()) {
            return new ArrayList<>();
        }

        List<TodoList> tree = new ArrayList<>();
        buildSubListsTree(listOpt.get(), tree, 0);
        return tree;
    }

    private void buildSubListsTree(TodoList list, List<TodoList> tree, int level) {
        list.setAllItemsIncludingSubLists(new ArrayList<>(list.getItems()));
        tree.add(list);

        for (TodoList subList : list.getSubLists()) {
            buildSubListsTree(subList, tree, level + 1);
        }
    }

    @Override
    public TodoList getListWithAllItemsAndSubLists(Long listId) {
        Optional<TodoList> listOpt = todoListRepository.findById(listId);
        if (!listOpt.isPresent()) {
            return null;
        }

        TodoList list = listOpt.get();

        List<TodoItem> allItems = getAllItemsRecursive(list);
        list.setAllItemsIncludingSubLists(allItems);

        return list;
    }
}