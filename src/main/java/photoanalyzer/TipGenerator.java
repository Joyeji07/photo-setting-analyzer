package photoanalyzer;

import java.util.Locale;

/** Writes a short, beginner-friendly explanation for each photo flagged as likely blurry. */
public final class TipGenerator {

    private static final double LONG_LENS_MM = 200;   // long lenses magnify shake the most
    private static final double VERY_SLOW_STOPS = 3;  // past this, only a tripod really helps

    /** Why the photo is probably blurry, and what to change next time. */
    public record Tip(String why, String fix) {
    }

    private TipGenerator() {
    }

    public static Tip tipFor(PhotoSettings photo) {
        // Only blurry photos get tips, so being called with a sharp one means a bug somewhere
        if (!BlurChecker.isLikelyBlurry(photo)) {
            throw new IllegalArgumentException(photo.fileName() + " is not flagged as blurry");
        }
        double focal = photo.effectiveFocalLength();
        double stops = BlurChecker.stopsTooSlow(photo);
        String safeShutter = SettingsFormatter.shutter(BlurChecker.slowestSafeShutter(focal));

        String why = String.format(Locale.ROOT, "%s is %s slower than %s, the slowest safe handheld speed at %s, ",
                SettingsFormatter.shutter(photo.shutterSeconds()), describeStops(stops), safeShutter,
                SettingsFormatter.focalLength(focal));
        // Barely over the limit usually means only slightly soft, so don't overstate it
        if (stops < 1.0 / 3) {
            why += "so it's borderline and might be a little soft.";
        } else {
            why += "so hand shake probably blurred it.";
        }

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

    /** Turns a number like 2.32 into "2.3 stops". */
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
