package com.fleetpulse.identity.domain.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fleetpulse.identity.domain.enums.UserStatus;
import com.fleetpulse.identity.domain.exception.InvalidUserDataException;
import com.fleetpulse.identity.domain.exception.InvalidUserStatusTransitionException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.function.BiConsumer;
import java.util.stream.Stream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** Testes unitários da entidade User, sem Spring. */
class UserTest {

    private static final Instant T0 = Instant.parse("2026-01-01T10:00:00Z");
    private static final Instant T1 = T0.plus(Duration.ofHours(1));
    private static final Clock CLOCK_T0 = Clock.fixed(T0, ZoneOffset.UTC);
    private static final Clock CLOCK_T1 = Clock.fixed(T1, ZoneOffset.UTC);

    private static final String NICKNAME = "Pedro";
    private static final String EMAIL = "pedro@fleetpulse.com";
    private static final String PASSWORD_HASH = "$2a$10$hashDeExemploSomenteParaTeste";

    private static User newUser() {
        return User.create(NICKNAME, EMAIL, PASSWORD_HASH, CLOCK_T0);
    }

    @Nested
    class Creation {

        @Test
        void createsActiveUserWithIdentityAndDates() {
            User user = newUser();

            assertThat(user.getId()).isNotNull();
            assertThat(user.getNickname()).isEqualTo(NICKNAME);
            assertThat(user.getEmail()).isEqualTo(EMAIL);
            assertThat(user.getPasswordHash()).isEqualTo(PASSWORD_HASH);
            assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
            assertThat(user.getCreatedAt()).isEqualTo(T0);
            assertThat(user.getUpdatedAt()).isEqualTo(T0);
        }

        @Test
        void generatesDifferentIdsForUsersWithSameData() {
            assertThat(newUser().getId()).isNotEqualTo(newUser().getId());
        }

        @Test
        void normalizesEmailAndNickname() {
            User user = User.create("  Pedro  ", "  Pedro@FleetPulse.COM ", PASSWORD_HASH, CLOCK_T0);

            assertThat(user.getNickname()).isEqualTo("Pedro");
            assertThat(user.getEmail()).isEqualTo("pedro@fleetpulse.com");
        }
    }

    @Nested
    class NicknameRules {

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t"})
        void rejectsMissingNickname(String nickname) {
            assertThatThrownBy(() -> User.create(nickname, EMAIL, PASSWORD_HASH, CLOCK_T0))
                    .isInstanceOf(InvalidUserDataException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {User.NICKNAME_MIN_LENGTH - 1, User.NICKNAME_MAX_LENGTH + 1})
        void rejectsNicknameOutsideLimits(int length) {
            assertThatThrownBy(() -> User.create("a".repeat(length), EMAIL, PASSWORD_HASH, CLOCK_T0))
                    .isInstanceOf(InvalidUserDataException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {User.NICKNAME_MIN_LENGTH, User.NICKNAME_MAX_LENGTH})
        void acceptsNicknameAtLimits(int length) {
            assertThat(User.create("a".repeat(length), EMAIL, PASSWORD_HASH, CLOCK_T0).getNickname())
                    .hasSize(length);
        }
    }

    @Nested
    class EmailRules {

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        void rejectsMissingEmail(String email) {
            assertThatThrownBy(() -> User.create(NICKNAME, email, PASSWORD_HASH, CLOCK_T0))
                    .isInstanceOf(InvalidUserDataException.class);
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "pedro.fleetpulse.com",      // sem @
                "pedro@",                    // sem domínio
                "@fleetpulse.com",           // sem parte local
                "pedro@fleetpulse",          // domínio sem ponto
                "pedro@fleet pulse.com",     // com espaço
                "pedro@@fleetpulse.com",     // dois @
                "pedro@fleet@pulse.com"      // dois @ separados
        })
        void rejectsInvalidFormat(String email) {
            assertThatThrownBy(() -> User.create(NICKNAME, email, PASSWORD_HASH, CLOCK_T0))
                    .isInstanceOf(InvalidUserDataException.class);
        }

        @Test
        void rejectsEmailLongerThanLimit() {
            String domain = "@fleetpulse.com";
            String email = "a".repeat(User.EMAIL_MAX_LENGTH - domain.length() + 1) + domain;

            assertThatThrownBy(() -> User.create(NICKNAME, email, PASSWORD_HASH, CLOCK_T0))
                    .isInstanceOf(InvalidUserDataException.class);
        }
    }

    @Nested
    class PasswordHashRules {

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        void rejectsMissingPasswordHash(String passwordHash) {
            assertThatThrownBy(() -> User.create(NICKNAME, EMAIL, passwordHash, CLOCK_T0))
                    .isInstanceOf(InvalidUserDataException.class);
        }

        @Test
        void toStringDoesNotExposePasswordHash() {
            assertThat(newUser().toString()).doesNotContain(PASSWORD_HASH);
        }
    }

    @Nested
    class StatusTransitions {

        @Test
        void deactivatesActiveUser() {
            User user = newUser();

            user.deactivate(CLOCK_T1);

            assertThat(user.getStatus()).isEqualTo(UserStatus.INACTIVE);
            assertThat(user.getUpdatedAt()).isEqualTo(T1);
        }

        @Test
        void activatesInactiveUser() {
            User user = userWithStatus(UserStatus.INACTIVE);

            user.activate(CLOCK_T1);

            assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
            assertThat(user.getUpdatedAt()).isEqualTo(T1);
        }

        @Test
        void blocksActiveUser() {
            User user = newUser();

            user.block(CLOCK_T1);

            assertThat(user.getStatus()).isEqualTo(UserStatus.BLOCKED);
            assertThat(user.getUpdatedAt()).isEqualTo(T1);
        }

        @Test
        void unblocksBlockedUser() {
            User user = userWithStatus(UserStatus.BLOCKED);

            user.unblock(CLOCK_T1);

            assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
            assertThat(user.getUpdatedAt()).isEqualTo(T1);
        }

        static Stream<Arguments> invalidTransitions() {
            BiConsumer<User, Clock> activate = User::activate;
            BiConsumer<User, Clock> deactivate = User::deactivate;
            BiConsumer<User, Clock> block = User::block;
            BiConsumer<User, Clock> unblock = User::unblock;
            return Stream.of(
                    Arguments.of(UserStatus.ACTIVE, "activate", activate),
                    Arguments.of(UserStatus.ACTIVE, "unblock", unblock),
                    Arguments.of(UserStatus.INACTIVE, "deactivate", deactivate),
                    Arguments.of(UserStatus.INACTIVE, "block", block),
                    Arguments.of(UserStatus.INACTIVE, "unblock", unblock),
                    Arguments.of(UserStatus.BLOCKED, "activate", activate),
                    Arguments.of(UserStatus.BLOCKED, "deactivate", deactivate),
                    Arguments.of(UserStatus.BLOCKED, "block", block));
        }

        @ParameterizedTest(name = "{1}() com status {0} é rejeitado")
        @MethodSource("invalidTransitions")
        void rejectsInvalidTransitionAndKeepsState(UserStatus initial, String action, BiConsumer<User, Clock> transition) {
            User user = userWithStatus(initial);

            assertThatThrownBy(() -> transition.accept(user, CLOCK_T1))
                    .isInstanceOf(InvalidUserStatusTransitionException.class)
                    .extracting("currentStatus").isEqualTo(initial);
            assertThat(user.getStatus()).isEqualTo(initial);
            assertThat(user.getUpdatedAt()).isEqualTo(T0);
        }

        private static User userWithStatus(UserStatus status) {
            User user = newUser();
            switch (status) {
                case ACTIVE -> { }
                case INACTIVE -> user.deactivate(CLOCK_T0);
                case BLOCKED -> user.block(CLOCK_T0);
            }
            return user;
        }
    }

    @Nested
    class Updates {

        @Test
        void updatesEmailNormalizingIt() {
            User user = newUser();

            user.updateEmail(" Novo@FleetPulse.com ", CLOCK_T1);

            assertThat(user.getEmail()).isEqualTo("novo@fleetpulse.com");
            assertThat(user.getUpdatedAt()).isEqualTo(T1);
        }

        @Test
        void updatesNickname() {
            User user = newUser();

            user.updateNickname("Pedro T.", CLOCK_T1);

            assertThat(user.getNickname()).isEqualTo("Pedro T.");
            assertThat(user.getUpdatedAt()).isEqualTo(T1);
        }

        @Test
        void updatesPasswordHash() {
            User user = newUser();

            user.updatePasswordHash("$2a$10$outroHashDeExemplo", CLOCK_T1);

            assertThat(user.getPasswordHash()).isEqualTo("$2a$10$outroHashDeExemplo");
            assertThat(user.getUpdatedAt()).isEqualTo(T1);
        }

        @Test
        void rejectsInvalidValuesAndKeepsPreviousState() {
            User user = newUser();

            assertThatThrownBy(() -> user.updateEmail("invalido", CLOCK_T1))
                    .isInstanceOf(InvalidUserDataException.class);
            assertThatThrownBy(() -> user.updateNickname("ab", CLOCK_T1))
                    .isInstanceOf(InvalidUserDataException.class);
            assertThatThrownBy(() -> user.updatePasswordHash(" ", CLOCK_T1))
                    .isInstanceOf(InvalidUserDataException.class);

            assertThat(user.getEmail()).isEqualTo(EMAIL);
            assertThat(user.getNickname()).isEqualTo(NICKNAME);
            assertThat(user.getPasswordHash()).isEqualTo(PASSWORD_HASH);
            assertThat(user.getUpdatedAt()).isEqualTo(T0);
        }

        @Test
        void sameValueDoesNotChangeUpdatedAt() {
            User user = newUser();

            user.updateEmail(EMAIL.toUpperCase(), CLOCK_T1);
            user.updateNickname(" " + NICKNAME + " ", CLOCK_T1);
            user.updatePasswordHash(PASSWORD_HASH, CLOCK_T1);

            assertThat(user.getUpdatedAt()).isEqualTo(T0);
        }
    }

    @Nested
    class IdentityAndDates {

        @Test
        void changesPreserveIdAndCreatedAtAndAdvanceUpdatedAt() {
            User user = newUser();
            var originalId = user.getId();
            Clock clockT2 = Clock.fixed(T1.plus(Duration.ofHours(1)), ZoneOffset.UTC);

            user.updateNickname("Outro Nome", CLOCK_T1);
            user.updateEmail("outro@fleetpulse.com", CLOCK_T1);
            user.block(clockT2);

            assertThat(user.getId()).isEqualTo(originalId);
            assertThat(user.getCreatedAt()).isEqualTo(T0);
            assertThat(user.getUpdatedAt()).isEqualTo(clockT2.instant());
        }

        @Test
        void updatedAtDoesNotGoBackWhenClockGoesBack() {
            User user = newUser();
            user.updateNickname("Outro Nome", CLOCK_T1);
            Clock earlierClock = Clock.fixed(T0.minus(Duration.ofMinutes(5)), ZoneOffset.UTC);

            user.updateEmail("outro@fleetpulse.com", earlierClock);

            assertThat(user.getEmail()).isEqualTo("outro@fleetpulse.com");
            assertThat(user.getUpdatedAt()).isEqualTo(T1);
        }

        @Test
        void equalityIsBasedOnId() {
            User user = newUser();

            assertThat(user).isEqualTo(user).isNotEqualTo(newUser());
        }
    }
}
