package com.agile.backlog.dto;

import com.agile.backlog.model.RoleType;
import jakarta.validation.constraints.NotNull;

/** Ajout d'un membre au projet avec un role Scrum. */
public record RoleRequest(
        @NotNull Long userId,
        @NotNull RoleType type) {
}
