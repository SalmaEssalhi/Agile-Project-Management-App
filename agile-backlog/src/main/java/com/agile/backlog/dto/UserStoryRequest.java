package com.agile.backlog.dto;

import com.agile.backlog.model.Priority;
import com.agile.backlog.model.Status;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * epicId est optionnel : sans Epic choisi, la UserStory est rattachee a l'Epic par defaut
 * du ProductBacklog (regle de l'UML). priorite et statut ont des valeurs par defaut
 * (SHOULD_HAVE et TO_DO) quand ils sont absents.
 */
public record UserStoryRequest(
        @NotBlank @Size(max = 200) String titre,
        @Size(max = 2000) String description,
        @Size(max = 2000) String criteresAcceptation,
        @Min(0) Integer storyPoints,
        @Min(0) Integer valeurMetier,
        Priority priorite,
        Status statut,
        Long epicId) {
}
