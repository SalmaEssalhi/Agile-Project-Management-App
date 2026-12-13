package com.agile.backlog.service;

import com.agile.backlog.model.Status;
import com.agile.backlog.model.Task;

import java.util.List;

public interface TaskService {

    Task create(Long userStoryId, Task task);

    Task findById(Long id);

    List<Task> findByUserStory(Long userStoryId);

    List<Task> findByAssignee(Long userId);

    Task update(Long id, Task data);

    Task changeStatus(Long id, Status statut);

    /** Affecte la task à un développeur du projet. */
    Task assign(Long taskId, Long userId);

    Task unassign(Long taskId);

    void delete(Long id);
}
