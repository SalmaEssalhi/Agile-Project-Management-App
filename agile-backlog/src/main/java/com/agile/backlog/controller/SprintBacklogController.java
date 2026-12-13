package com.agile.backlog.controller;

import com.agile.backlog.dto.SprintBacklogRequest;
import com.agile.backlog.dto.SprintBacklogResponse;
import com.agile.backlog.dto.UserStoryResponse;
import com.agile.backlog.mapper.SprintBacklogMapper;
import com.agile.backlog.mapper.UserStoryMapper;
import com.agile.backlog.service.SprintBacklogService;
import com.agile.backlog.service.UserStoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Sprints et sélection des User Stories (cahier des charges, 4.4 / 6.4). */
@RestController
@RequestMapping("/api")
public class SprintBacklogController {

    private final SprintBacklogService sprintService;
    private final UserStoryService userStoryService;
    private final SprintBacklogMapper sprintMapper;
    private final UserStoryMapper userStoryMapper;

    public SprintBacklogController(SprintBacklogService sprintService, UserStoryService userStoryService,
                                   SprintBacklogMapper sprintMapper, UserStoryMapper userStoryMapper) {
        this.sprintService = sprintService;
        this.userStoryService = userStoryService;
        this.sprintMapper = sprintMapper;
        this.userStoryMapper = userStoryMapper;
    }

    @PostMapping("/projects/{projectId}/sprints")
    @ResponseStatus(HttpStatus.CREATED)
    public SprintBacklogResponse create(@PathVariable Long projectId,
                                        @Valid @RequestBody SprintBacklogRequest request) {
        return sprintMapper.toResponse(sprintService.create(projectId, sprintMapper.toEntity(request)));
    }

    @GetMapping("/projects/{projectId}/sprints")
    public List<SprintBacklogResponse> findByProject(@PathVariable Long projectId) {
        return sprintMapper.toResponseList(sprintService.findByProject(projectId));
    }

    @GetMapping("/sprints/{id}")
    public SprintBacklogResponse findById(@PathVariable Long id) {
        return sprintMapper.toResponse(sprintService.findById(id));
    }

    @PutMapping("/sprints/{id}")
    public SprintBacklogResponse update(@PathVariable Long id, @Valid @RequestBody SprintBacklogRequest request) {
        return sprintMapper.toResponse(sprintService.update(id, sprintMapper.toEntity(request)));
    }

    @DeleteMapping("/sprints/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        sprintService.delete(id);
    }

    /** User Stories sélectionnées pour ce sprint. */
    @GetMapping("/sprints/{id}/user-stories")
    public List<UserStoryResponse> userStories(@PathVariable Long id) {
        return userStoryMapper.toResponseList(userStoryService.findBySprint(id));
    }

    /** Sélectionne une User Story du Product Backlog pour le sprint. */
    @PutMapping("/sprints/{sprintId}/user-stories/{userStoryId}")
    public SprintBacklogResponse addUserStory(@PathVariable Long sprintId, @PathVariable Long userStoryId) {
        return sprintMapper.toResponse(sprintService.addUserStory(sprintId, userStoryId));
    }

    /** Retire une User Story du sprint (elle reste dans le Product Backlog). */
    @DeleteMapping("/sprints/{sprintId}/user-stories/{userStoryId}")
    public SprintBacklogResponse removeUserStory(@PathVariable Long sprintId, @PathVariable Long userStoryId) {
        return sprintMapper.toResponse(sprintService.removeUserStory(sprintId, userStoryId));
    }
}