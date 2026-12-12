package com.agile.backlog.dto;



/** Pas de motDePasse ici : on n'expose jamais le mot de passe. */
public record UserResponse(Long id, String nom, String email) {
}
