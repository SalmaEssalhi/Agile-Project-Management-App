package com.agile.backlog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductBacklogRequest(
        @NotBlank @Size(max = 150) String nom,
        @Size(max = 2000) String description) {
}
