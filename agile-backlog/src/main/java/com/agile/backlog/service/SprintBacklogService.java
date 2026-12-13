package com.agile.backlog.service;

import com.agile.backlog.model.SprintBacklog;

import java.util.List;

public interface SprintBacklogService {

    SprintBacklog create(Long projectId, SprintBacklog sprint);

    SprintBacklog findById(Long id);

    List<SprintBacklog> findByProject(Long projectId);

    SprintBacklog update(Long id, SprintBacklog data);

    /** Sélectionne une User Story du Product Backlog pour ce sprint. */
    SprintBacklog addUserStory(Long sprintId, Long userStoryId);

    SprintBacklog removeUserStory(Long sprintId, Long userStoryId);

    void delete(Long id);
}
