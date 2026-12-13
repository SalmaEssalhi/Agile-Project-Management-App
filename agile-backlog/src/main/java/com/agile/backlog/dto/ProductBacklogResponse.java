package com.agile.backlog.dto;



public record ProductBacklogResponse(
        Long id,
        String nom,
        String description,
        Long projectId) {
}
