package com.agile.backlog.dto;

import com.agile.backlog.model.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TaskRequest(
        @NotBlank @Size(max = 200) String titre,
        @Size(max = 2000) String description,
        Status statut,
        Long assigneeId) {
}
