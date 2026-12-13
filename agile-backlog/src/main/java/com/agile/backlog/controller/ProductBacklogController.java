package com.agile.backlog.controller;

import com.agile.backlog.dto.*;
import com.agile.backlog.mapper.EpicMapper;
import com.agile.backlog.mapper.ProductBacklogMapper;
import com.agile.backlog.mapper.UserStoryMapper;
import com.agile.backlog.service.EpicService;
import com.agile.backlog.service.ProductBacklogService;
import com.agile.backlog.service.UserStoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Product Backlog, ses Epics et ses User Stories (cahier des charges, 4.1 / 4.3 / 6.3). */
@RestController
@RequestMapping("/api")
public class ProductBacklogController {

    private final ProductBacklogService backlogService;
    private final EpicService epicService;
    private final UserStoryService userStoryService;
    private final ProductBacklogMapper backlogMapper;
    private final EpicMapper epicMapper;
    private final UserStoryMapper userStoryMapper;

    public ProductBacklogController(ProductBacklogService backlogService, EpicService epicService,
                                    UserStoryService userStoryService, ProductBacklogMapper backlogMapper,
                                    EpicMapper epicMapper, UserStoryMapper userStoryMapper) {
        this.backlogService = backlogService;
        this.epicService = epicService;
        this.userStoryService = userStoryService;
        this.backlogMapper = backlogMapper;
        this.epicMapper = epicMapper;
        this.userStoryMapper = userStoryMapper;
    }

    // ------------------------------------------------------------------ product backlog

    @GetMapping("/projects/{projectId}/product-backlog")
    public ProductBacklogResponse findByProject(@PathVariable Long projectId) {
        return backlogMapper.toResponse(backlogService.findByProject(projectId));
    }

    @GetMapping("/product-backlogs/{id}")
    public ProductBacklogResponse findById(@PathVariable Long id) {
        return backlogMapper.toResponse(backlogService.findById(id));
    }

    @PutMapping("/product-backlogs/{id}")
    public ProductBacklogResponse update(@PathVariable Long id, @Valid @RequestBody ProductBacklogRequest request) {
        return backlogMapper.toResponse(backlogService.update(id, backlogMapper.toEntity(request)));
    }

    // ------------------------------------------------------------------ user stories du backlog

    /** Product Backlog priorisé : tri MoSCoW puis valeur métier décroissante (fait par le service). */
    @GetMapping("/projects/{projectId}/user-stories")
    public List<UserStoryResponse> backlogUserStories(@PathVariable Long projectId) {
        return userStoryMapper.toResponseList(userStoryService.findByProject(projectId));
    }

    /** epicId optionnel dans le corps : sans lui, la story va dans l'Epic par défaut. */
    @PostMapping("/projects/{projectId}/user-stories")
    @ResponseStatus(HttpStatus.CREATED)
    public UserStoryResponse createUserStory(@PathVariable Long projectId,
                                             @Valid @RequestBody UserStoryRequest request) {
        return userStoryMapper.toResponse(
                userStoryService.create(projectId, request.epicId(), userStoryMapper.toEntity(request)));
    }

    // ------------------------------------------------------------------ epics

    @GetMapping("/product-backlogs/{backlogId}/epics")
    public List<EpicResponse> epics(@PathVariable Long backlogId) {
        return epicMapper.toResponseList(epicService.findByProductBacklog(backlogId));
    }

    @PostMapping("/product-backlogs/{backlogId}/epics")
    @ResponseStatus(HttpStatus.CREATED)
    public EpicResponse createEpic(@PathVariable Long backlogId, @Valid @RequestBody EpicRequest request) {
        return epicMapper.toResponse(epicService.create(backlogId, epicMapper.toEntity(request)));
    }

    @GetMapping("/epics/{id}")
    public EpicResponse findEpic(@PathVariable Long id) {
        return epicMapper.toResponse(epicService.findById(id));
    }

    @PutMapping("/epics/{id}")
    public EpicResponse updateEpic(@PathVariable Long id, @Valid @RequestBody EpicRequest request) {
        return epicMapper.toResponse(epicService.update(id, epicMapper.toEntity(request)));
    }

    @DeleteMapping("/epics/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEpic(@PathVariable Long id) {
        epicService.delete(id);
    }

    /** Visualisation des User Stories liées à un Epic (4.3). */
    @GetMapping("/epics/{id}/user-stories")
    public List<UserStoryResponse> epicUserStories(@PathVariable Long id) {
        return userStoryMapper.toResponseList(userStoryService.findByEpic(id));
    }
}