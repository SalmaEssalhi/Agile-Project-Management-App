package com.agile.backlog.controller;

import com.agile.backlog.dto.*;
import com.agile.backlog.mapper.TaskMapper;
import com.agile.backlog.mapper.UserStoryMapper;
import com.agile.backlog.model.UserStory;
import com.agile.backlog.service.TaskService;
import com.agile.backlog.service.UserStoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** User Stories et leurs Tasks (cahier des charges, 4.5 / 4.6 / 6.5). La création passe par le Product Backlog. */
@RestController
@RequestMapping("/api")
public class UserStoryController {

    private final UserStoryService userStoryService;
    private final TaskService taskService;
    private final UserStoryMapper userStoryMapper;
    private final TaskMapper taskMapper;

    public UserStoryController(UserStoryService userStoryService, TaskService taskService,
                               UserStoryMapper userStoryMapper, TaskMapper taskMapper) {
        this.userStoryService = userStoryService;
        this.taskService = taskService;
        this.userStoryMapper = userStoryMapper;
        this.taskMapper = taskMapper;
    }

    /** Vue détaillée avec les Tasks (6.5). */
    @GetMapping("/user-stories/{id}")
    @Transactional(readOnly = true) // toDetailResponse parcourt story.getTasks() (relation LAZY)
    public UserStoryDetailResponse findById(@PathVariable Long id) {
        return userStoryMapper.toDetailResponse(userStoryService.findById(id));
    }

    /**
     * Modifie le contenu. Si le corps contient un statut et/ou un epicId, ils sont appliqués aussi,
     * par les mêmes méthodes de service que les endpoints dédiés (règles métier identiques).
     */
    @PutMapping("/user-stories/{id}")
    @Transactional // une seule transaction : pas de modification à moitié appliquée
    public UserStoryResponse update(@PathVariable Long id, @Valid @RequestBody UserStoryRequest request) {
        UserStory story = userStoryService.update(id, userStoryMapper.toEntity(request));
        if (request.epicId() != null) {
            story = userStoryService.moveToEpic(id, request.epicId());
        }
        if (request.statut() != null) {
            story = userStoryService.changeStatus(id, request.statut());
        }
        return userStoryMapper.toResponse(story);
    }

    @PatchMapping("/user-stories/{id}/status")
    public UserStoryResponse changeStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        return userStoryMapper.toResponse(userStoryService.changeStatus(id, request.statut()));
    }

    @PatchMapping("/user-stories/{id}/epic")
    public UserStoryResponse moveToEpic(@PathVariable Long id, @RequestParam Long epicId) {
        return userStoryMapper.toResponse(userStoryService.moveToEpic(id, epicId));
    }

    @DeleteMapping("/user-stories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        userStoryService.delete(id);
    }

    // ------------------------------------------------------------------ tasks d'une user story

    @GetMapping("/user-stories/{id}/tasks")
    @Transactional(readOnly = true) // TaskMapper lit l'assignee (relation LAZY)
    public List<TaskResponse> tasks(@PathVariable Long id) {
        return taskMapper.toResponseList(taskService.findByUserStory(id));
    }

    @PostMapping("/user-stories/{id}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public TaskResponse createTask(@PathVariable Long id, @Valid @RequestBody TaskRequest request) {
        var task = taskService.create(id, taskMapper.toEntity(request));
        if (request.assigneeId() != null) {
            task = taskService.assign(task.getId(), request.assigneeId());
        }
        if (request.statut() != null) {
            task = taskService.changeStatus(task.getId(), request.statut());
        }
        return taskMapper.toResponse(task);
    }
}