package com.agile.backlog.dto;

import com.agile.backlog.model.Status;
import jakarta.validation.constraints.NotNull;

/** Changement de statut d'une UserStory ou d'une Task (To Do, In Progress, Blocked...). */
public record StatusUpdateRequest(@NotNull Status statut) {
}
