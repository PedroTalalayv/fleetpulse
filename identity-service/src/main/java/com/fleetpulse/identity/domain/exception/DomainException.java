package com.fleetpulse.identity.domain.exception;

/** Base das exceções de regra de negócio. */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }
}
