package com.utp.quesale.iam.domain;

import com.utp.quesale.iam.domain.aggregates.AccountDeletion;
import com.utp.quesale.iam.domain.events.StudentAccountDeletedEvent;
import com.utp.quesale.iam.domain.exceptions.AccountDeletionNotPendingException;
import com.utp.quesale.iam.domain.exceptions.InvalidDeletionConfirmationException;
import com.utp.quesale.iam.domain.exceptions.TooManyVerificationAttemptsException;
import com.utp.quesale.iam.domain.exceptions.VerificationTokenExpiredException;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class AccountDeletionTest {

    private static final Instant NOW = Instant.parse("2026-12-02T10:00:00Z");
    private static final Duration GRACE = Duration.ofDays(30);

    @Test
    void requestSchedulesTheDeletionAfterTheGracePeriod() {
        AccountDeletion deletion = AccountDeletion.request(7L, GRACE, NOW);

        assertTrue(deletion.isPending());
        assertEquals(NOW.plus(GRACE), deletion.getScheduledFor());
        assertFalse(deletion.isDue(NOW.plus(Duration.ofDays(29))));
        assertTrue(deletion.isDue(NOW.plus(GRACE)));
    }

    @Test
    void cancelledRequestIsNeverDue() {
        AccountDeletion deletion = AccountDeletion.request(7L, GRACE, NOW);

        deletion.cancel(NOW.plusSeconds(60));

        assertEquals(AccountDeletion.Status.CANCELLED, deletion.getStatus());
        assertFalse(deletion.isDue(NOW.plus(Duration.ofDays(40))));
        assertThrows(AccountDeletionNotPendingException.class, () -> deletion.cancel(NOW));
    }

    @Test
    void immediateConfirmationNeedsTheCodeAndTheWord() {
        AccountDeletion deletion = AccountDeletion.request(7L, GRACE, NOW);
        deletion.issueImmediateCode("hash-ok", Duration.ofMinutes(15), NOW);

        assertThrows(InvalidDeletionConfirmationException.class,
                () -> deletion.confirmImmediately("hash-ok", "eliminar", NOW.plusSeconds(30)));
        assertThrows(InvalidDeletionConfirmationException.class,
                () -> deletion.confirmImmediately("hash-bad", "ELIMINAR", NOW.plusSeconds(30)));

        deletion.confirmImmediately("hash-ok", "ELIMINAR", NOW.plusSeconds(60));

        assertTrue(deletion.isDue(NOW.plusSeconds(60)));
        assertEquals(2, deletion.getFailedAttempts());
    }

    @Test
    void immediateConfirmationFailsWithoutCodeOrWhenExpired() {
        AccountDeletion deletion = AccountDeletion.request(7L, GRACE, NOW);
        assertThrows(InvalidDeletionConfirmationException.class,
                () -> deletion.confirmImmediately("x", "ELIMINAR", NOW));

        deletion.issueImmediateCode("hash-ok", Duration.ofMinutes(15), NOW);
        assertThrows(VerificationTokenExpiredException.class,
                () -> deletion.confirmImmediately("hash-ok", "ELIMINAR", NOW.plus(Duration.ofMinutes(15))));
    }

    @Test
    void tooManyWrongAttemptsLockTheCode() {
        AccountDeletion deletion = AccountDeletion.request(7L, GRACE, NOW);
        deletion.issueImmediateCode("hash-ok", Duration.ofMinutes(15), NOW);
        for (int i = 0; i < AccountDeletion.MAX_ATTEMPTS; i++)
            assertThrows(InvalidDeletionConfirmationException.class,
                    () -> deletion.confirmImmediately("bad", "ELIMINAR", NOW));

        assertThrows(TooManyVerificationAttemptsException.class,
                () -> deletion.confirmImmediately("hash-ok", "ELIMINAR", NOW));
    }

    @Test
    void completingADueRequestRaisesTheDeletedEvent() {
        AccountDeletion deletion = AccountDeletion.request(7L, GRACE, NOW);
        assertThrows(AccountDeletionNotPendingException.class, () -> deletion.complete(NOW));

        Instant due = NOW.plus(GRACE);
        deletion.complete(due);

        assertEquals(AccountDeletion.Status.COMPLETED, deletion.getStatus());
        var events = deletion.pullDomainEvents();
        assertEquals(1, events.size());
        assertEquals(new StudentAccountDeletedEvent(7L, due), events.get(0));
    }
}
