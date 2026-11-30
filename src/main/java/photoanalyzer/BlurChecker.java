package photoanalyzer;

/**
 * Flags photos that were probably blurred by hand shake, using the "reciprocal rule":
 * handheld, the shutter should be at least 1 / focal length (e.g. 1/50s at 50mm).
 * It only looks at the settings, not the actual pixels (I cut pixel analysis from the scope).
 */
public final class BlurChecker {

    private BlurChecker() {
    }

    /** The slowest shutter speed, in seconds, that's usually safe handheld at this focal length. */
    public static double slowestSafeShutter(double focalLength) {
        return 1.0 / focalLength;
    }

    /** True if the photo has both values the blur rule needs: shutter speed and focal length. */
    public static boolean canCheck(PhotoSettings photo) {
        return photo.shutterSeconds() != null && photo.effectiveFocalLength() != null;
    }

    /** True when the shutter was slower than the rule allows. */
    public static boolean isLikelyBlurry(PhotoSettings photo) {
        if (!canCheck(photo)) {
            return false; // no evidence either way
        }
        return photo.shutterSeconds() > slowestSafeShutter(photo.effectiveFocalLength());
    }

    /** How many stops too slow the shutter was. */
    public static double stopsTooSlow(PhotoSettings photo) {
        // Each stop doubles the time, so I use log2 instead of subtracting:
        // 1/15s vs 1/60s is 4x the time = 2 stops
        double safe = slowestSafeShutter(photo.effectiveFocalLength());
        return Math.log(photo.shutterSeconds() / safe) / Math.log(2);
    }
}
