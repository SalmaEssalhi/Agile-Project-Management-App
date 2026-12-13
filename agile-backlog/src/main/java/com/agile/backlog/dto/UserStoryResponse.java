package com.agile.backlog.dto;

import com.agile.backlog.model.Priority;
import com.agile.backlog.model.Status;

public record UserStoryResponse(
        Long id,
        String titre,
        String description,
        String criteresAcceptation,
        Integer storyPoints,
        Integer valeurMetier,
        Priority priorite,
        Status statut,
        Long epicId,
        Long sprintBacklogId) {
}
