package photoanalyzer;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** The most-used value of each setting across a set of photos. */
public class SettingsSummary {

    /** A setting label (like "f/2.8") and how many photos used it. */
    public record ValueCount(String value, long count) {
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
        return new SettingsSummary(
                mostCommon(photos, p -> SettingsFormatter.aperture(p.aperture())),
                mostCommon(photos, p -> SettingsFormatter.shutter(p.shutterSeconds())),
                mostCommon(photos, p -> SettingsFormatter.iso(p.iso())),
                mostCommon(photos, p -> SettingsFormatter.focalLength(p.focalLength())));
    }

    /**
     * Finds the label used by the most photos, or null if no photo has this setting.
     *
     * <p>Counting the formatted labels instead of the raw doubles groups values that are
     * equal to a photographer but not to a computer: one camera may store 1/60s as
     * 0.016666 and another as 0.0167, and both should count as "1/60s".
     *
     * <p>On a tie the label seen first wins (LinkedHashMap keeps insertion order and
     * the photos are sorted by name), so the result is the same every run.
     */
    static ValueCount mostCommon(List<PhotoSettings> photos, Function<PhotoSettings, String> label) {
        Map<String, Long> counts = photos.stream()
                .map(label)
                .filter(value -> !value.equals(SettingsFormatter.MISSING))
                .collect(Collectors.groupingBy(Function.identity(), LinkedHashMap::new, Collectors.counting()));

        ValueCount best = null;
        for (Map.Entry<String, Long> entry : counts.entrySet()) {
            if (best == null || entry.getValue() > best.count()) {
                best = new ValueCount(entry.getKey(), entry.getValue());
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
