package com.fleetpulse.identity.domain.enums;

/** Status da conta do usuário. */
public enum UserStatus {
    ACTIVE,
    /** Desligado por motivo comum; reversível com activate(). */
    INACTIVE,
    /** Bloqueado por segurança; só sai com unblock(). */
    BLOCKED
}
