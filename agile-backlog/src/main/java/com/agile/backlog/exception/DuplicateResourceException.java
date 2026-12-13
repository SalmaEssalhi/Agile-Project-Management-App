package com.agile.backlog.exception;

/** Levée quand une ressource existe déjà (email, rôle déjà attribué, ...) -> HTTP 409. */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
