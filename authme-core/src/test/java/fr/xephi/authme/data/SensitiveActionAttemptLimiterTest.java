package fr.xephi.authme.data;

import org.junit.jupiter.api.Test;

import static fr.xephi.authme.data.SensitiveActionAttemptLimiter.MAX_FAILED_ATTEMPTS;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

/**
 * Test for {@link SensitiveActionAttemptLimiter}.
 */
class SensitiveActionAttemptLimiterTest {

    @Test
    void shouldLockAfterMaxFailures() {
        // given
        SensitiveActionAttemptLimiter limiter = new SensitiveActionAttemptLimiter();

        // when / then
        for (int i = 1; i < MAX_FAILED_ATTEMPTS; ++i) {
            assertThat(limiter.registerFailure("Bobby"), equalTo(false));
            assertThat(limiter.isLocked("bobby"), equalTo(false));
        }
        assertThat(limiter.registerFailure("BOBBY"), equalTo(true));
        assertThat(limiter.isLocked("Bobby"), equalTo(true));
        assertThat(limiter.isLocked("other"), equalTo(false));
    }

    @Test
    void shouldUnlockOnReset() {
        // given
        SensitiveActionAttemptLimiter limiter = new SensitiveActionAttemptLimiter();
        for (int i = 0; i < MAX_FAILED_ATTEMPTS; ++i) {
            limiter.registerFailure("bobby");
        }

        // when
        limiter.reset("Bobby");

        // then
        assertThat(limiter.isLocked("bobby"), equalTo(false));
    }
}
