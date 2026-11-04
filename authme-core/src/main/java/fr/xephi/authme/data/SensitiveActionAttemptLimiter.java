package fr.xephi.authme.data;

import fr.xephi.authme.initialization.HasCleanup;
import fr.xephi.authme.util.expiring.TimedCounter;

import javax.inject.Inject;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Limits failed password or TOTP checks on the actions a logged-in player can take on their own account
 * (change password, unregister, remove two-factor auth). Without a limit, a hijacked session (e.g. one
 * resumed by IP) is an unlimited oracle to brute-force the account password or the TOTP code.
 */
public class SensitiveActionAttemptLimiter implements HasCleanup {

    static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCKOUT_MINUTES = 10;

    // Each failure renews the expiration, so the lockout lasts until the player stops trying
    private final TimedCounter<String> failedAttempts = new TimedCounter<>(LOCKOUT_MINUTES, TimeUnit.MINUTES);

    @Inject
    public SensitiveActionAttemptLimiter() {
    }

    /**
     * Returns whether the player has used up their attempts. A locked player must be refused
     * without checking the submitted secret, so the check gives no answer to keep guessing against.
     *
     * @param name the player name
     * @return true if the player may not try again for now
     */
    public boolean isLocked(String name) {
        return failedAttempts.get(normalize(name)) >= MAX_FAILED_ATTEMPTS;
    }

    /**
     * Records a failed check.
     *
     * @param name the player name
     * @return true if this failure used up the player's last attempt
     */
    public boolean registerFailure(String name) {
        String key = normalize(name);
        failedAttempts.increment(key);
        return failedAttempts.get(key) >= MAX_FAILED_ATTEMPTS;
    }

    /**
     * Clears the failures of a player who passed the check.
     *
     * @param name the player name
     */
    public void reset(String name) {
        failedAttempts.remove(normalize(name));
    }

    @Override
    public void performCleanup() {
        failedAttempts.removeExpiredEntries();
    }

    private static String normalize(String name) {
        return name.toLowerCase(Locale.ROOT);
    }
}
