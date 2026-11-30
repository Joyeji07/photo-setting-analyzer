package photoanalyzer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Finds the most-used value of each setting across all photos. */
public class SettingsSummary {

    /** A setting label (like "f/2.8") and how many photos used it. */
    public record ValueCount(String value, int count) {
    }

    private final ValueCount aperture;
    private final ValueCount shutter;
    private final ValueCount iso;
    private final ValueCount focalLength;

    private SettingsSummary(ValueCount aperture, ValueCount shutter, ValueCount iso, ValueCount focalLength) {
        this.aperture = aperture;
        this.shutter = shutter;
        this.iso = iso;
        this.focalLength = focalLength;
    }

    public static SettingsSummary of(List<PhotoSettings> photos) {
        List<String> apertures = new ArrayList<>();
        List<String> shutters = new ArrayList<>();
        List<String> isos = new ArrayList<>();
        List<String> focalLengths = new ArrayList<>();

        // I count the formatted labels instead of the raw numbers, because 0.016666 and
        // 0.0167 are both "1/60s" to a photographer but different doubles to Java
        for (PhotoSettings p : photos) {
            apertures.add(SettingsFormatter.aperture(p.aperture()));
            shutters.add(SettingsFormatter.shutter(p.shutterSeconds()));
            isos.add(SettingsFormatter.iso(p.iso()));
            focalLengths.add(SettingsFormatter.focalLength(p.focalLength()));
        }
        return new SettingsSummary(mostCommon(apertures), mostCommon(shutters),
                mostCommon(isos), mostCommon(focalLengths));
    }

    /** Returns the label that appears most often, or null if every value was missing. */
    static ValueCount mostCommon(List<String> labels) {
        // LinkedHashMap remembers the order values were added, so on a tie
        // the value from the first photo wins and the result is the same every run
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String label : labels) {
            if (label.equals(SettingsFormatter.MISSING)) {
                continue;
            }
            counts.put(label, counts.getOrDefault(label, 0) + 1);
        }

        ValueCount best = null;
        for (String label : counts.keySet()) {
            int count = counts.get(label);
            if (best == null || count > best.count()) {
                best = new ValueCount(label, count);
            }
        }
        return best;
    }

    public ValueCount aperture() {
        return aperture;
    }

    public ValueCount shutter() {
        return shutter;
    }

    public ValueCount iso() {
        return iso;
    }

    public ValueCount focalLength() {
        return focalLength;
    }
}
