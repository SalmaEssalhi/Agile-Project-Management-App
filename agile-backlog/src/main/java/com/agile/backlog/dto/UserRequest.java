package com.agile.backlog.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Creation / modification d'un utilisateur (jamais de renvoi du mot de passe). */
public record UserRequest(
        @NotBlank @Size(max = 100) String nom,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(min = 8, max = 100) String motDePasse) {
}
