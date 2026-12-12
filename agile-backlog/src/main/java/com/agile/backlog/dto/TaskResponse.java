package com.agile.backlog.dto;

import com.agile.backlog.model.Status;

public record TaskResponse(
        Long id,
        String titre,
        String description,
        Status statut,
        Long userStoryId,
        Long assigneeId,
        String assigneeNom) {
}
