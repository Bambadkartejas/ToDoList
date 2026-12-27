package com.todolist.storage;

import com.todolist.model.Task;

import java.util.List;
import java.util.Optional;

/**
 * Persistence abstraction for To-Do tasks.
 */
public interface TaskRepository {

    List<Task> findAll();

    Optional<Task> findById(int id);

    Task save(Task task);

    boolean deleteById(int id);

    void clearAll();
}
