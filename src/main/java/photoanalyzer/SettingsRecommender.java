package photoanalyzer;

/**
 * Suggests settings that would have kept a blurry photo sharp without making it darker.
 * A faster shutter lets in less light, so that light has to come back from a higher ISO
 * or a wider aperture (the "exposure triangle").
 */
public final class SettingsRecommender {

    // Standard shutter speeds in seconds, fastest first (cameras step in 1/3 stops)
    static final double[] SHUTTER_SPEEDS = {
        1 / 8000.0, 1 / 6400.0, 1 / 5000.0, 1 / 4000.0, 1 / 3200.0, 1 / 2500.0, 1 / 2000.0, 1 / 1600.0,
        1 / 1250.0, 1 / 1000.0, 1 / 800.0, 1 / 640.0, 1 / 500.0, 1 / 400.0, 1 / 320.0, 1 / 250.0,
        1 / 200.0, 1 / 160.0, 1 / 125.0, 1 / 100.0, 1 / 80.0, 1 / 60.0, 1 / 50.0, 1 / 40.0,
        1 / 30.0, 1 / 25.0, 1 / 20.0, 1 / 15.0, 1 / 13.0, 1 / 10.0, 1 / 8.0, 1 / 6.0,
        1 / 5.0, 1 / 4.0, 0.3, 0.4, 0.5, 0.6, 0.8, 1.0
    };

    static final int[] ISO_VALUES = {
        100, 125, 160, 200, 250, 320, 400, 500, 640, 800, 1000, 1250, 1600, 2000, 2500, 3200,
        4000, 5000, 6400, 8000, 10000, 12800
    };

    // Standard f-numbers, widest first
    static final double[] APERTURES = {
        1.4, 1.6, 1.8, 2.0, 2.2, 2.5, 2.8, 3.2, 3.5, 4.0, 4.5, 5.0, 5.6, 6.3, 7.1, 8.0,
        9.0, 10, 11, 13, 14, 16, 18, 20, 22
    };

    // My own choice: above ISO 6400 most beginner cameras get really grainy
    static final int MAX_RECOMMENDED_ISO = 6400;

    // Most kit lenses can't open wider than f/1.8
    static final double WIDEST_COMMON_APERTURE = 1.8;

    /** The suggested settings. If needsTripod is true, there isn't enough light to fix it handheld. */
    public record Recommendation(double shutterSeconds, double aperture, int iso, boolean needsTripod) {
    }

    private SettingsRecommender() {
    }

    /**
     * Returns recommended settings for a blurry photo, or null if the photo isn't blurry
     * or is missing its aperture or ISO (then we can't work out how much light is needed).
     */
    public static Recommendation recommend(PhotoSettings photo) {
        if (!BlurChecker.isLikelyBlurry(photo) || photo.aperture() == null || photo.iso() == null) {
            return null;
        }

        double newShutter = fastEnoughShutter(BlurChecker.slowestSafeShutter(photo.effectiveFocalLength()));
        double lostStops = log2(photo.shutterSeconds() / newShutter);

        // Raise ISO first. Every camera can do that, but EXIF doesn't tell us
        // how wide this lens can open. Each lost stop doubles the ISO needed.
        double neededIso = photo.iso() * Math.pow(2, lostStops);
        if (neededIso <= MAX_RECOMMENDED_ISO) {
            return new Recommendation(newShutter, photo.aperture(), nearestIso(neededIso), false);
        }

        // ISO alone isn't enough, so open the aperture for the rest.
        // One stop wider = f-number divided by sqrt(2)
        double remainingStops = log2(neededIso / MAX_RECOMMENDED_ISO);
        double neededAperture = photo.aperture() / Math.pow(Math.sqrt(2), remainingStops);
        if (neededAperture < WIDEST_COMMON_APERTURE) {
            return new Recommendation(photo.shutterSeconds(), photo.aperture(), photo.iso(), true);
        }
        return new Recommendation(newShutter, wideEnoughAperture(neededAperture), MAX_RECOMMENDED_ISO, false);
    }

    /** The slowest standard shutter speed that is still fast enough. */
    static double fastEnoughShutter(double safeSeconds) {
        double best = SHUTTER_SPEEDS[0];
        for (double speed : SHUTTER_SPEEDS) {
            if (speed <= safeSeconds) {
                best = speed;
            }
        }
        return best;
    }

    /** The standard ISO closest to the needed value. */
    static int nearestIso(double needed) {
        // Compare in stops (log2), not plain subtraction, because going from 100 to 200
        // is the same brightness change as going from 3200 to 6400
        int best = ISO_VALUES[0];
        for (int iso : ISO_VALUES) {
            if (Math.abs(log2(iso / needed)) < Math.abs(log2(best / needed))) {
                best = iso;
            }
        }
        return best;
    }

    /** The narrowest standard aperture that still lets in enough light. */
    static double wideEnoughAperture(double needed) {
        double best = APERTURES[0];
        for (double fNumber : APERTURES) {
            if (fNumber <= needed) {
                best = fNumber;
            }
        }
        return best;
    }

    private static double log2(double value) {
        return Math.log(value) / Math.log(2);
    }
}
