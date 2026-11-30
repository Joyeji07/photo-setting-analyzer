package photoanalyzer;

import java.util.Locale;

/** Writes a short, beginner-friendly explanation for each photo flagged as likely blurry. */
public final class TipGenerator {

    /** Above this, the lens is long enough that stabilization makes a real difference. */
    private static final double LONG_LENS_MM = 200;

    /** Beyond this many stops, a faster shutter alone usually can't fix it handheld. */
    private static final double VERY_SLOW_STOPS = 3;

    /** Why the photo is probably blurry, and what to change next time. */
    public record Tip(String why, String fix) {
    }

    private TipGenerator() {
    }

    /**
     * @throws IllegalArgumentException if the photo isn't flagged as likely blurry, because there's
     *                                  nothing to explain and it signals a bug in the caller
     */
    public static Tip tipFor(PhotoSettings photo) {
        if (!BlurChecker.isLikelyBlurry(photo)) {
            throw new IllegalArgumentException(photo.fileName() + " is not flagged as blurry");
        }
        double focal = photo.effectiveFocalLength();
        double stops = BlurChecker.stopsTooSlow(photo);
        String safeShutter = SettingsFormatter.shutter(BlurChecker.slowestSafeShutter(focal));

        String why = String.format(Locale.ROOT,
                "%s is %s slower than %s, the slowest safe handheld speed at %s, so hand shake probably blurred it.",
                SettingsFormatter.shutter(photo.shutterSeconds()), describeStops(stops), safeShutter,
                SettingsFormatter.focalLength(focal));

        String fix;
        if (stops > VERY_SLOW_STOPS) {
            fix = "This is too dark to shoot handheld. Use a tripod or set the camera on something solid, "
                    + "or add more light.";
        } else if (focal >= LONG_LENS_MM) {
            fix = "Use " + safeShutter + " or faster. Long lenses magnify every small movement, "
                    + "so turn on image stabilization if your lens or camera has it.";
        } else {
            fix = "Use " + safeShutter + " or faster, or brace your elbows against your body or a wall.";
        }
        return new Tip(why, fix);
    }

    /** "1 stop", "2.3 stops", or "less than a third of a stop" (cameras adjust in 1/3-stop steps). */
    static String describeStops(double stops) {
        if (stops < 1.0 / 3) {
            return "less than a third of a stop";
        }
        double rounded = Math.round(stops * 10) / 10.0;
        if (rounded == 1.0) {
            return "1 stop";
        }
        return String.format(Locale.ROOT, "%.1f stops", rounded);
    }
}
