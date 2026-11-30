package photoanalyzer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Saves the results as a CSV file (one row per photo) that opens in Excel or Numbers. */
public final class CsvExporter {

    static final String HEADER = "file,aperture,shutter_seconds,shutter,iso,focal_length_mm,focal_length_35mm,"
            + "likely_blurry,recommended_shutter,recommended_aperture,recommended_iso,needs_tripod";

    private CsvExporter() {
    }

    public static void export(List<PhotoSettings> photos, Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (PhotoSettings photo : photos) {
            lines.add(toRow(photo));
        }
        Files.write(file, lines);
    }

    static String toRow(PhotoSettings p) {
        String shutterLabel = "";
        if (p.shutterSeconds() != null) {
            shutterLabel = SettingsFormatter.shutter(p.shutterSeconds());
        }
        String iso = "";
        if (p.iso() != null) {
            iso = String.valueOf(p.iso());
        }
        String blurry = "";
        if (BlurChecker.canCheck(p)) {
            blurry = String.valueOf(BlurChecker.isLikelyBlurry(p));
        }

        // Recommendation columns stay empty for sharp photos
        String recShutter = "";
        String recAperture = "";
        String recIso = "";
        String tripod = "";
        SettingsRecommender.Recommendation rec = SettingsRecommender.recommend(p);
        if (rec != null) {
            tripod = String.valueOf(rec.needsTripod());
            if (!rec.needsTripod()) {
                recShutter = SettingsFormatter.shutter(rec.shutterSeconds());
                recAperture = SettingsFormatter.aperture(rec.aperture());
                recIso = String.valueOf(rec.iso());
            }
        }

        // I keep the raw shutter seconds next to the "1/250s" label because
        // a spreadsheet can sort numbers but not text
        return escape(p.fileName()) + "," + number(p.aperture()) + "," + number(p.shutterSeconds()) + ","
                + shutterLabel + "," + iso + "," + number(p.focalLength()) + "," + number(p.focalLength35mm()) + ","
                + blurry + "," + recShutter + "," + recAperture + "," + recIso + "," + tripod;
    }

    private static String number(Double value) {
        // Double.toString always writes "2.8". String.format can write "2,8" on computers
        // set to German or French, which would split one number into two CSV columns
        if (value == null) {
            return "";
        }
        return Double.toString(value);
    }

    /** Puts quotes around file names with commas or quotes so they stay in one column. */
    static String escape(String field) {
        if (field.contains(",") || field.contains("\"") || field.contains("\n")) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }
        return field;
    }
}
