package com.agile.backlog.controller;

import com.agile.backlog.dto.ProjectResponse;
import com.agile.backlog.dto.TaskResponse;
import com.agile.backlog.dto.UserRequest;
import com.agile.backlog.dto.UserResponse;
import com.agile.backlog.mapper.ProjectMapper;
import com.agile.backlog.mapper.TaskMapper;
import com.agile.backlog.mapper.UserMapper;
import com.agile.backlog.service.ProjectService;
import com.agile.backlog.service.TaskService;
import com.agile.backlog.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Utilisateurs (cahier des charges, section 7). */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final ProjectService projectService;
    private final TaskService taskService;
    private final UserMapper userMapper;
    private final ProjectMapper projectMapper;
    private final TaskMapper taskMapper;

    public UserController(UserService userService, ProjectService projectService, TaskService taskService,
                          UserMapper userMapper, ProjectMapper projectMapper, TaskMapper taskMapper) {
        this.userService = userService;
        this.projectService = projectService;
        this.taskService = taskService;
        this.userMapper = userMapper;
        this.projectMapper = projectMapper;
        this.taskMapper = taskMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody UserRequest request) {
        return userMapper.toResponse(userService.create(userMapper.toEntity(request)));
    }

    @GetMapping
    public List<UserResponse> findAll() {
        return userMapper.toResponseList(userService.findAll());
    }

    @GetMapping("/{id}")
    public UserResponse findById(@PathVariable Long id) {
        return userMapper.toResponse(userService.findById(id));
    }

    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
        return userMapper.toResponse(userService.update(id, userMapper.toEntity(request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        userService.delete(id);
    }

    /** Projets dont l'utilisateur est membre. */
    @GetMapping("/{id}/projects")
    public List<ProjectResponse> projects(@PathVariable Long id) {
        userService.findById(id); // 404 si l'utilisateur n'existe pas
        return projectMapper.toResponseList(projectService.findByUser(id));
    }

    /** Tasks affectées à l'utilisateur (tableau de bord, section 8). */
    @GetMapping("/{id}/tasks")
    @Transactional(readOnly = true) // le mapper lit l'assignee (relation LAZY)
    public List<TaskResponse> tasks(@PathVariable Long id) {
        return taskMapper.toResponseList(taskService.findByAssignee(id));
    }
}