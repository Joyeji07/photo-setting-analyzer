package photoanalyzer;

/** Turns raw EXIF numbers into the labels photographers actually use, like "f/2.8" or "1/250s". */
public final class SettingsFormatter {
    static final String MISSING = "-";

    private SettingsFormatter() {
    }

    public static String aperture(Double fNumber) {
        return fNumber == null ? MISSING : "f/" + trimZero(fNumber);
    }

    /**
     * Fast shutter speeds are written as fractions (1/250s) and slow ones as seconds (2s),
     * matching what cameras show on screen.
     */
    public static String shutter(Double seconds) {
        if (seconds == null) {
            return MISSING;
        }
        if (seconds >= 1) {
            return trimZero(seconds) + "s";
        }
        // Rounding 1/seconds avoids labels like "1/249.99s" from floating-point error
        return "1/" + Math.round(1 / seconds) + "s";
    }

    public static String iso(Integer iso) {
        return iso == null ? MISSING : "ISO " + iso;
    }

    public static String focalLength(Double millimeters) {
        return millimeters == null ? MISSING : trimZero(millimeters) + "mm";
    }

    /** Shows 8.0 as "8" but keeps one decimal for values like 2.8 or 5.1. */
    private static String trimZero(double value) {
        double rounded = Math.round(value * 10) / 10.0;
        if (rounded == Math.rint(rounded)) {
            return String.valueOf((long) rounded);
        }
        return String.valueOf(rounded);
    }
}
