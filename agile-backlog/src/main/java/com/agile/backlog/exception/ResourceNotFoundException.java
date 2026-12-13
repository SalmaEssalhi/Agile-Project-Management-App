package com.agile.backlog.exception;

/** Levée quand une ressource (User, Project, Epic, ...) n'existe pas -> HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " introuvable avec l'id " + id);
    }
}
