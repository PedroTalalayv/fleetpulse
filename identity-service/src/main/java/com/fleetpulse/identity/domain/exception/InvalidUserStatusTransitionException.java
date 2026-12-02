package com.fleetpulse.identity.domain.exception;

import com.fleetpulse.identity.domain.enums.UserStatus;

/** Transição de status não permitida. */
public class InvalidUserStatusTransitionException extends DomainException {

    private final UserStatus currentStatus;
    private final UserStatus targetStatus;

    public InvalidUserStatusTransitionException(String action, UserStatus currentStatus, UserStatus targetStatus) {
        super("Não é possível " + action + " um usuário com status " + currentStatus + ".");
        this.currentStatus = currentStatus;
        this.targetStatus = targetStatus;
    }

    public UserStatus getCurrentStatus() {
        return currentStatus;
    }

    public UserStatus getTargetStatus() {
        return targetStatus;
    }
}
