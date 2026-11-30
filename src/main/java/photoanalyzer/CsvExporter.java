package photoanalyzer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Saves the analysis as a CSV file, one row per photo, so it can be sorted and charted in a spreadsheet. */
public final class CsvExporter {

    static final String HEADER = "file,aperture,shutter_seconds,shutter,iso,focal_length_mm,focal_length_35mm,"
            + "likely_blurry,recommended_shutter,recommended_aperture,recommended_iso,needs_tripod";

    private CsvExporter() {
    }

    /** Writes the header plus one row per photo, replacing the file if it already exists. */
    public static void export(List<PhotoSettings> photos, Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (PhotoSettings photo : photos) {
            lines.add(toRow(photo));
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    static String toRow(PhotoSettings p) {
        Optional<SettingsRecommender.Recommendation> rec = SettingsRecommender.recommend(p);
        // The raw shutter value (seconds) is kept next to the friendly label because a
        // spreadsheet can sort and average numbers but not text like "1/250s".
        List<String> fields = List.of(
                escape(p.fileName()),
                number(p.aperture()),
                number(p.shutterSeconds()),
                p.shutterSeconds() == null ? "" : SettingsFormatter.shutter(p.shutterSeconds()),
                p.iso() == null ? "" : String.valueOf(p.iso()),
                number(p.focalLength()),
                number(p.focalLength35mm()),
                BlurChecker.canCheck(p) ? String.valueOf(BlurChecker.isLikelyBlurry(p)) : "",
                rec.filter(r -> !r.needsTripod()).map(r -> SettingsFormatter.shutter(r.shutterSeconds())).orElse(""),
                rec.filter(r -> !r.needsTripod()).map(r -> SettingsFormatter.aperture(r.aperture())).orElse(""),
                rec.filter(r -> !r.needsTripod()).map(r -> String.valueOf(r.iso())).orElse(""),
                rec.map(r -> String.valueOf(r.needsTripod())).orElse(""));
        return String.join(",", fields);
    }

    /**
     * Missing values become empty cells. Double.toString is used instead of String.format because
     * format() follows the computer's language settings, and with German or French settings it writes 2.8
     * as "2,8", which would split one number into two CSV columns.
     */
    private static String number(Double value) {
        return value == null ? "" : Double.toString(value);
    }

    /**
     * Quotes a field that contains a comma, quote, or line break, doubling any quotes inside
     * (the standard CSV rule), so a file named {@code trip, day 1.jpg} stays in one column.
     */
    static String escape(String field) {
        if (field.contains(",") || field.contains("\"") || field.contains("\n") || field.contains("\r")) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }
        return field;
    }
}
