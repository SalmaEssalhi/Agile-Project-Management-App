package com.agile.backlog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EpicRequest(
        @NotBlank @Size(max = 150) String titre,
        @Size(max = 2000) String description) {
}
