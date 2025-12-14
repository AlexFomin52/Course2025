package com.example.todo.repository;

import com.example.todo.model.TodoList;
import com.example.todo.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TodoListRepository extends JpaRepository<TodoList, Long> {
    
    Page<TodoList> findByOwner(User owner, Pageable pageable);
    
    List<TodoList> findByOwnerAndParentListIsNull(User owner);
    
    @Query("SELECT tl FROM TodoList tl WHERE tl.owner = :user OR :user MEMBER OF tl.sharedUsers")
    Page<TodoList> findAccessibleLists(@Param("user") User user, Pageable pageable);
    
    @Query("SELECT tl FROM TodoList tl WHERE tl.owner = :user AND tl.parentList IS NULL")
    List<TodoList> findRootListsByOwner(@Param("user") User user);
    
    List<TodoList> findByParentList(TodoList parentList);
}