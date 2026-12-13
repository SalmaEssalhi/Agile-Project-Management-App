package com.agile.backlog.dto;

import com.agile.backlog.model.Priority;
import com.agile.backlog.model.Status;
import java.util.List;

/** Detail d'une UserStory avec ses Tasks (section 6.5 du cahier des charges). */
public record UserStoryDetailResponse(
        Long id,
        String titre,
        String description,
        String criteresAcceptation,
        Integer storyPoints,
        Integer valeurMetier,
        Priority priorite,
        Status statut,
        Long epicId,
        Long sprintBacklogId,
        List<TaskResponse> tasks) {
}
