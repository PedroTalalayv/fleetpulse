package com.fleetpulse.identity.domain.exception;

/** Dado de usuário inválido. */
public class InvalidUserDataException extends DomainException {

    public InvalidUserDataException(String message) {
        super(message);
    }
}
