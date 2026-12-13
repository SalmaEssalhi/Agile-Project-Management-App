package com.agile.backlog.dto;

import com.agile.backlog.model.RoleType;

public record RoleResponse(
        Long id,
        Long userId,
        String userNom,
        Long projectId,
        RoleType type) {
}
