package com.agile.backlog.controller;

import com.agile.backlog.dto.StatusUpdateRequest;
import com.agile.backlog.dto.TaskRequest;
import com.agile.backlog.dto.TaskResponse;
import com.agile.backlog.mapper.TaskMapper;
import com.agile.backlog.model.Task;
import com.agile.backlog.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/**
 * Tasks (cahier des charges, 4.6). Création et liste : /api/user-stories/{id}/tasks.
 * Les @Transactional servent à garder la session ouverte pendant le mapping (assignee LAZY,
 * spring.jpa.open-in-view=false).
 */
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;
    private final TaskMapper taskMapper;

    public TaskController(TaskService taskService, TaskMapper taskMapper) {
        this.taskService = taskService;
        this.taskMapper = taskMapper;
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public TaskResponse findById(@PathVariable Long id) {
        return taskMapper.toResponse(taskService.findById(id));
    }

    /** Modifie titre/description ; applique aussi statut et assigneeId s'ils sont présents. */
    @PutMapping("/{id}")
    @Transactional
    public TaskResponse update(@PathVariable Long id, @Valid @RequestBody TaskRequest request) {
        Task task = taskService.update(id, taskMapper.toEntity(request));
        if (request.assigneeId() != null) {
            task = taskService.assign(id, request.assigneeId());
        }
        if (request.statut() != null) {
            task = taskService.changeStatus(id, request.statut());
        }
        return taskMapper.toResponse(task);
    }

    @PatchMapping("/{id}/status")
    @Transactional
    public TaskResponse changeStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        return taskMapper.toResponse(taskService.changeStatus(id, request.statut()));
    }

    /** Affecte la task à un développeur du projet (règle vérifiée par le service). */
    @PutMapping("/{id}/assignee/{userId}")
    @Transactional
    public TaskResponse assign(@PathVariable Long id, @PathVariable Long userId) {
        return taskMapper.toResponse(taskService.assign(id, userId));
    }

    @DeleteMapping("/{id}/assignee")
    @Transactional
    public TaskResponse unassign(@PathVariable Long id) {
        return taskMapper.toResponse(taskService.unassign(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        taskService.delete(id);
    }
}