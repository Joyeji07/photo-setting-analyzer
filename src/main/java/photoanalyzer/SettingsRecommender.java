package photoanalyzer;

import java.util.Optional;

/**
 * Suggests settings that would have kept a blurry photo sharp without making it darker.
 *
 * <p>Making the shutter faster lets in less light. To keep the same brightness, that light has to
 * come back from somewhere else in the "exposure triangle": a higher ISO or a wider aperture.
 */
public final class SettingsRecommender {

    /** Standard 1/3-stop shutter speeds in seconds, fastest first, as shown on most cameras. */
    static final double[] SHUTTER_SPEEDS = {
        1 / 8000.0, 1 / 6400.0, 1 / 5000.0, 1 / 4000.0, 1 / 3200.0, 1 / 2500.0, 1 / 2000.0, 1 / 1600.0,
        1 / 1250.0, 1 / 1000.0, 1 / 800.0, 1 / 640.0, 1 / 500.0, 1 / 400.0, 1 / 320.0, 1 / 250.0,
        1 / 200.0, 1 / 160.0, 1 / 125.0, 1 / 100.0, 1 / 80.0, 1 / 60.0, 1 / 50.0, 1 / 40.0,
        1 / 30.0, 1 / 25.0, 1 / 20.0, 1 / 15.0, 1 / 13.0, 1 / 10.0, 1 / 8.0, 1 / 6.0,
        1 / 5.0, 1 / 4.0, 0.3, 0.4, 0.5, 0.6, 0.8, 1.0
    };

    /** Standard 1/3-stop ISO values. */
    static final int[] ISO_VALUES = {
        100, 125, 160, 200, 250, 320, 400, 500, 640, 800, 1000, 1250, 1600, 2000, 2500, 3200,
        4000, 5000, 6400, 8000, 10000, 12800
    };

    /** Standard 1/3-stop f-numbers, widest first. */
    static final double[] APERTURES = {
        1.4, 1.6, 1.8, 2.0, 2.2, 2.5, 2.8, 3.2, 3.5, 4.0, 4.5, 5.0, 5.6, 6.3, 7.1, 8.0,
        9.0, 10, 11, 13, 14, 16, 18, 20, 22
    };

    /**
     * A design choice, not a hard limit: above ISO 6400, beginner cameras and phones get grainy
     * enough that opening the aperture or using a tripod is the better fix.
     */
    static final int MAX_RECOMMENDED_ISO = 6400;

    /** Kit lenses rarely open wider than this, so recommending f/1.4 would usually be unusable. */
    static final double WIDEST_COMMON_APERTURE = 1.8;

    /**
     * Suggested settings. When {@code needsTripod} is true there isn't enough light to fix the
     * photo handheld, and the other fields just repeat the original settings.
     */
    public record Recommendation(double shutterSeconds, double aperture, int iso, boolean needsTripod) {
    }

    private SettingsRecommender() {
    }

    /**
     * Recommends settings for a photo flagged as likely blurry.
     *
     * @return empty if the photo isn't blurry, or if its aperture or ISO is missing (then there's
     *         no way to work out how much light the new settings need to make up)
     */
    public static Optional<Recommendation> recommend(PhotoSettings photo) {
        if (!BlurChecker.isLikelyBlurry(photo) || photo.aperture() == null || photo.iso() == null) {
            return Optional.empty();
        }

        double newShutter = fastEnoughShutter(BlurChecker.slowestSafeShutter(photo.effectiveFocalLength()));
        // Light lost by the faster shutter, in stops (each stop halves the light)
        double lostStops = log2(photo.shutterSeconds() / newShutter);

        // ISO goes up first: every camera can raise ISO, but we can't tell from EXIF how wide this
        // particular lens opens. Grain from higher ISO is also easier to live with than blur.
        double neededIso = photo.iso() * Math.pow(2, lostStops);
        if (neededIso <= MAX_RECOMMENDED_ISO) {
            return Optional.of(new Recommendation(newShutter, photo.aperture(), nearestIso(neededIso), false));
        }

        // ISO alone isn't enough: make up the rest by opening the aperture.
        // One stop of light = dividing the f-number by sqrt(2), so N stops = dividing by 2^(N/2).
        double remainingStops = log2(neededIso / MAX_RECOMMENDED_ISO);
        double neededAperture = photo.aperture() / Math.pow(2, remainingStops / 2);
        if (neededAperture < WIDEST_COMMON_APERTURE) {
            return Optional.of(new Recommendation(photo.shutterSeconds(), photo.aperture(), photo.iso(), true));
        }
        return Optional.of(new Recommendation(newShutter, wideEnoughAperture(neededAperture),
                MAX_RECOMMENDED_ISO, false));
    }

    /** The slowest standard shutter speed that is still at least as fast as {@code safeSeconds}. */
    static double fastEnoughShutter(double safeSeconds) {
        double best = SHUTTER_SPEEDS[0];
        for (double speed : SHUTTER_SPEEDS) {
            if (speed <= safeSeconds) {
                best = speed;
            }
        }
        return best;
    }

    /**
     * The standard ISO closest to {@code needed}. Distance is measured in stops (log scale)
     * because the gap from 100 to 200 is as big a change in brightness as 3200 to 6400.
     */
    static int nearestIso(double needed) {
        int best = ISO_VALUES[0];
        for (int iso : ISO_VALUES) {
            if (Math.abs(log2(iso / needed)) < Math.abs(log2(best / needed))) {
                best = iso;
            }
        }
        return best;
    }

    /** The narrowest standard aperture that still lets in at least as much light as {@code needed}. */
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
