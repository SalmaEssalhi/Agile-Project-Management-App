package com.agile.backlog.controller;

import com.agile.backlog.dto.ProjectRequest;
import com.agile.backlog.dto.ProjectResponse;
import com.agile.backlog.dto.RoleRequest;
import com.agile.backlog.dto.RoleResponse;
import com.agile.backlog.mapper.ProjectMapper;
import com.agile.backlog.mapper.RoleMapper;
import com.agile.backlog.service.ProjectService;
import com.agile.backlog.service.RoleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Projets et membres (un Role relie un User à un Project avec un RoleType). */
@RestController
@RequestMapping("/api")
public class ProjectController {

    private final ProjectService projectService;
    private final RoleService roleService;
    private final ProjectMapper projectMapper;
    private final RoleMapper roleMapper;

    public ProjectController(ProjectService projectService, RoleService roleService,
                             ProjectMapper projectMapper, RoleMapper roleMapper) {
        this.projectService = projectService;
        this.roleService = roleService;
        this.projectMapper = projectMapper;
        this.roleMapper = roleMapper;
    }

    // ------------------------------------------------------------------ projets

    /** Crée aussi le ProductBacklog et son Epic par défaut (fait par le service). */
    @PostMapping("/projects")
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse create(@Valid @RequestBody ProjectRequest request) {
        return projectMapper.toResponse(projectService.create(projectMapper.toEntity(request)));
    }

    @GetMapping("/projects")
    public List<ProjectResponse> findAll() {
        return projectMapper.toResponseList(projectService.findAll());
    }

    @GetMapping("/projects/{id}")
    public ProjectResponse findById(@PathVariable Long id) {
        return projectMapper.toResponse(projectService.findById(id));
    }

    @PutMapping("/projects/{id}")
    public ProjectResponse update(@PathVariable Long id, @Valid @RequestBody ProjectRequest request) {
        return projectMapper.toResponse(projectService.update(id, projectMapper.toEntity(request)));
    }

    @DeleteMapping("/projects/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        projectService.delete(id);
    }

    // ------------------------------------------------------------------ membres

    @GetMapping("/projects/{projectId}/members")
    @Transactional(readOnly = true) // RoleMapper lit le nom de l'utilisateur (relation LAZY)
    public List<RoleResponse> members(@PathVariable Long projectId) {
        return roleMapper.toResponseList(roleService.findByProject(projectId));
    }

    @PostMapping("/projects/{projectId}/members")
    @ResponseStatus(HttpStatus.CREATED)
    public RoleResponse addMember(@PathVariable Long projectId, @Valid @RequestBody RoleRequest request) {
        return roleMapper.toResponse(roleService.assign(request.userId(), projectId, request.type()));
    }

    @DeleteMapping("/members/{roleId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeMember(@PathVariable Long roleId) {
        roleService.remove(roleId);
    }
}