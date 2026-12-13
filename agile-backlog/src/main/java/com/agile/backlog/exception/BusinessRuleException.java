package com.agile.backlog.exception;

/** Levée quand une règle métier Scrum n'est pas respectée -> HTTP 422. */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
