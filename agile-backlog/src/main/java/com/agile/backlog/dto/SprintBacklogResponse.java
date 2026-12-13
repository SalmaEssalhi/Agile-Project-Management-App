package com.agile.backlog.dto;

import java.time.LocalDate;

public record SprintBacklogResponse(
        Long id,
        String nom,
        String objectif,
        LocalDate dateDebut,
        LocalDate dateFin,
        Long projectId) {
}
