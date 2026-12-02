package com.fleetpulse.identity.domain.entity;

import com.fleetpulse.identity.domain.enums.UserStatus;
import com.fleetpulse.identity.domain.exception.InvalidUserDataException;
import com.fleetpulse.identity.domain.exception.InvalidUserStatusTransitionException;
import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

/** Usuário da plataforma. Identidade global da pessoa, sem vínculo com empresa. */
public final class User {

    public static final int NICKNAME_MIN_LENGTH = 3;
    public static final int NICKNAME_MAX_LENGTH = 50;
    public static final int EMAIL_MAX_LENGTH = 254;

    // Validação simples de formato: parte local, um @ e domínio com ponto.
    private static final Pattern EMAIL_FORMAT = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final UUID id;
    private String nickname;
    private String email;
    private String passwordHash;
    private UserStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    private User(UUID id, String nickname, String email, String passwordHash, UserStatus status, Instant createdAt) {
        this.id = id;
        this.nickname = nickname;
        this.email = email;
        this.passwordHash = passwordHash;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }

    /** Cria um usuário ativo. Recebe o hash da senha, nunca a senha em texto puro. */
    public static User create(String nickname, String email, String passwordHash, Clock clock) {
        Objects.requireNonNull(clock, "clock");
        return new User(
                UUID.randomUUID(),
                validateNickname(nickname),
                validateEmail(email),
                validatePasswordHash(passwordHash),
                UserStatus.ACTIVE,
                clock.instant());
    }

    /** INACTIVE → ACTIVE. */
    public void activate(Clock clock) {
        changeStatus("ativar", UserStatus.INACTIVE, UserStatus.ACTIVE, clock);
    }

    /** ACTIVE → INACTIVE. */
    public void deactivate(Clock clock) {
        changeStatus("inativar", UserStatus.ACTIVE, UserStatus.INACTIVE, clock);
    }

    /** ACTIVE → BLOCKED. */
    public void block(Clock clock) {
        changeStatus("bloquear", UserStatus.ACTIVE, UserStatus.BLOCKED, clock);
    }

    /** BLOCKED → ACTIVE. */
    public void unblock(Clock clock) {
        changeStatus("desbloquear", UserStatus.BLOCKED, UserStatus.ACTIVE, clock);
    }

    public void updateNickname(String newNickname, Clock clock) {
        Objects.requireNonNull(clock, "clock");
        String validated = validateNickname(newNickname);
        if (!validated.equals(nickname)) {
            nickname = validated;
            touch(clock);
        }
    }

    public void updateEmail(String newEmail, Clock clock) {
        Objects.requireNonNull(clock, "clock");
        String validated = validateEmail(newEmail);
        if (!validated.equals(email)) {
            email = validated;
            touch(clock);
        }
    }

    public void updatePasswordHash(String newPasswordHash, Clock clock) {
        Objects.requireNonNull(clock, "clock");
        String validated = validatePasswordHash(newPasswordHash);
        if (!validated.equals(passwordHash)) {
            passwordHash = validated;
            touch(clock);
        }
    }

    private void changeStatus(String action, UserStatus requiredStatus, UserStatus targetStatus, Clock clock) {
        Objects.requireNonNull(clock, "clock");
        if (status != requiredStatus) {
            throw new InvalidUserStatusTransitionException(action, status, targetStatus);
        }
        status = targetStatus;
        touch(clock);
    }

    // Não deixa updatedAt retroceder se o relógio voltar no tempo.
    private void touch(Clock clock) {
        Instant now = clock.instant();
        if (now.isAfter(updatedAt)) {
            updatedAt = now;
        }
    }

    private static String validateNickname(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidUserDataException("O nickname é obrigatório.");
        }
        String stripped = value.strip();
        int length = stripped.codePointCount(0, stripped.length());
        if (length < NICKNAME_MIN_LENGTH || length > NICKNAME_MAX_LENGTH) {
            throw new InvalidUserDataException("O nickname deve ter entre "
                    + NICKNAME_MIN_LENGTH + " e " + NICKNAME_MAX_LENGTH + " caracteres.");
        }
        return stripped;
    }

    private static String validateEmail(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidUserDataException("O e-mail é obrigatório.");
        }
        String normalized = value.strip().toLowerCase(Locale.ROOT);
        if (normalized.length() > EMAIL_MAX_LENGTH) {
            throw new InvalidUserDataException("O e-mail deve ter no máximo " + EMAIL_MAX_LENGTH + " caracteres.");
        }
        if (!EMAIL_FORMAT.matcher(normalized).matches()) {
            throw new InvalidUserDataException("O e-mail não tem um formato válido.");
        }
        return normalized;
    }

    private static String validatePasswordHash(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidUserDataException("O hash da senha é obrigatório.");
        }
        return value;
    }

    public UUID getId() {
        return id;
    }

    public String getNickname() {
        return nickname;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof User user && id.equals(user.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    // Não expõe hash nem dados pessoais.
    @Override
    public String toString() {
        return "User[id=" + id + ", status=" + status + "]";
    }
}
