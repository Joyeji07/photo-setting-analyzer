package photoanalyzer;

/**
 * Flags photos that were probably blurred by hand shake, using the "reciprocal rule":
 * handheld, the shutter should be at least as fast as 1 / focal length (e.g. 1/50s at 50mm).
 *
 * <p>This only looks at settings, not pixels, so it can't see motion blur from a moving subject
 * or tell if the camera was on a tripod. That trade-off keeps the tool simple and fast; analyzing
 * the image itself was cut from the project scope (see the Eisenhower matrix).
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

    /**
     * True when the shutter was slower than the reciprocal rule allows.
     * Photos missing the shutter speed or focal length are never flagged, since there's no evidence.
     */
    public static boolean isLikelyBlurry(PhotoSettings photo) {
        if (!canCheck(photo)) {
            return false;
        }
        return photo.shutterSeconds() > slowestSafeShutter(photo.effectiveFocalLength());
    }

    /**
     * How many stops slower than the safe speed the shutter was (positive = too slow).
     *
     * <p>Photographers measure light in stops, where each stop doubles or halves the exposure
     * time. So the gap is log2(actual / safe), not a plain subtraction: 1/15s vs 1/60s is 2 stops.
     */
    public static double stopsTooSlow(PhotoSettings photo) {
        double safe = slowestSafeShutter(photo.effectiveFocalLength());
        return Math.log(photo.shutterSeconds() / safe) / Math.log(2);
    }
}
