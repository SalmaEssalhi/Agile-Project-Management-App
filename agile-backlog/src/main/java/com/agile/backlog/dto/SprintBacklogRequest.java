package com.agile.backlog.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record SprintBacklogRequest(
        @NotBlank @Size(max = 150) String nom,
        @Size(max = 1000) String objectif,
        LocalDate dateDebut,
        LocalDate dateFin) {

    @JsonIgnore
    @AssertTrue(message = "dateFin doit etre apres ou egale a dateDebut")
    public boolean isPeriodeValide() {
        return dateDebut == null || dateFin == null || !dateFin.isBefore(dateDebut);
    }
}
