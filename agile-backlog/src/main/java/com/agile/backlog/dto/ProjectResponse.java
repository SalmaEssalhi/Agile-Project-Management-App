package com.agile.backlog.dto;

import java.time.LocalDate;

public record ProjectResponse(
        Long id,
        String nom,
        String description,
        LocalDate dateDebut,
        LocalDate dateFin,
        Long productBacklogId) {
}
