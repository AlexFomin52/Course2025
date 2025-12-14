package com.example.todo.model;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "todo_lists")
public class TodoList {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_list_id")
    private TodoList parentList;

    @OneToMany(mappedBy = "parentList", cascade = CascadeType.ALL)
    private List<TodoList> subLists = new ArrayList<>();

    @OneToMany(mappedBy = "todoList", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TodoItem> items = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "list_sharing",
            joinColumns = @JoinColumn(name = "list_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )

    private Set<User> sharedUsers = new HashSet<>();

    public TodoList() {}

    public TodoList(String name) {
        this.name = name;
    }

    public TodoList(String name, User owner) {
        this.name = name;
        this.owner = owner;
    }

    public TodoList(Long id, String name, User owner) {
        this.id = id;
        this.name = name;
        this.owner = owner;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public TodoList getParentList() {
        return parentList;
    }

    public void setParentList(TodoList parentList) {
        this.parentList = parentList;
    }

    public List<TodoList> getSubLists() {
        return subLists;
    }

    public void setSubLists(List<TodoList> subLists) {
        this.subLists = subLists;
    }

    public List<TodoItem> getItems() {
        return items;
    }

    public void setItems(List<TodoItem> items) {
        this.items = items;
    }

    public Set<User> getSharedUsers() {
        return sharedUsers;
    }

    public void setSharedUsers(Set<User> sharedUsers) {
        this.sharedUsers = sharedUsers;
    }

    public void addItem(TodoItem item) {
        items.add(item);
        item.setTodoList(this);
    }

    public void removeItem(TodoItem item) {
        items.remove(item);
        item.setTodoList(null);
    }

    public void addSubList(TodoList subList) {
        subLists.add(subList);
        subList.setParentList(this);
    }

    public void removeSubList(TodoList subList) {
        subLists.remove(subList);
        subList.setParentList(null);
    }

    public void shareWithUser(User user) {
        sharedUsers.add(user);
    }

    public void unshareWithUser(User user) {
        sharedUsers.remove(user);
    }
    @Transient
    private List<TodoItem> allItemsIncludingSubLists;

    public List<TodoItem> getAllItemsIncludingSubLists() {
        return allItemsIncludingSubLists;
    }

    public void setAllItemsIncludingSubLists(List<TodoItem> allItemsIncludingSubLists) {
        this.allItemsIncludingSubLists = allItemsIncludingSubLists;
    }

    public List<TodoItem> getAllItemsRecursive() {
        List<TodoItem> allItems = new ArrayList<>(this.items);

        for (TodoList subList : this.subLists) {
            allItems.addAll(subList.getAllItemsRecursive());
        }

        return allItems;
    }

    public List<TodoList> getAllSubListsRecursive() {
        List<TodoList> allSubLists = new ArrayList<>(this.subLists);

        for (TodoList subList : this.subLists) {
            allSubLists.addAll(subList.getAllSubListsRecursive());
        }

        return allSubLists;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        TodoList todoList = (TodoList) o;

        return id != null ? id.equals(todoList.id) : todoList.id == null;
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "TodoList{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", owner=" + (owner != null ? owner.getUsername() : "null") +
                '}';
    }

}