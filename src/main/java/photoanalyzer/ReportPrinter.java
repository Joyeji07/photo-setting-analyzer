package photoanalyzer;

import java.util.List;

/** Builds the text report shown in the terminal. */
public class ReportPrinter {

    /**
     * Builds the whole report as one string. Returning a String instead of printing directly
     * keeps the formatting easy to test and lets the caller decide where the text goes.
     *
     * @param folderName   the folder that was scanned
     * @param photoCount   how many photo files were found
     * @param photos       photos that had camera settings
     * @param skipped      one message per photo that couldn't be analyzed
     */
    public String render(String folderName, int photoCount, List<PhotoSettings> photos, List<String> skipped) {
        StringBuilder out = new StringBuilder();
        out.append("Photo Settings Analyzer\n");
        out.append("Folder: ").append(folderName).append('\n');
        out.append(String.format("Found %d photos: %d with camera settings, %d skipped%n",
                photoCount, photos.size(), skipped.size()));

        if (!photos.isEmpty()) {
            appendSummary(out, SettingsSummary.of(photos));
            appendSettingsTable(out, photos);
        }
        if (!skipped.isEmpty()) {
            out.append("\nSkipped\n");
            for (String message : skipped) {
                out.append("  ").append(message).append('\n');
            }
        }
        return out.toString();
    }

    private void appendSummary(StringBuilder out, SettingsSummary summary) {
        out.append("\nMost-used settings\n");
        appendSummaryLine(out, "Aperture", summary.aperture());
        appendSummaryLine(out, "Shutter speed", summary.shutter());
        appendSummaryLine(out, "ISO", summary.iso());
        appendSummaryLine(out, "Focal length", summary.focalLength());
    }

    private void appendSummaryLine(StringBuilder out, String name, SettingsSummary.ValueCount valueCount) {
        if (valueCount == null) {
            out.append(String.format("  %-14s (not recorded)%n", name));
            return;
        }
        String photoWord = valueCount.count() == 1 ? "photo" : "photos";
        out.append(String.format("  %-14s %-9s (%d %s)%n", name, valueCount.value(), valueCount.count(), photoWord));
    }

    private void appendSettingsTable(StringBuilder out, List<PhotoSettings> photos) {
        out.append("\nSettings per photo\n");
        for (PhotoSettings p : photos) {
            out.append(String.format("  %-24s %-7s %-8s %-9s %s%n", p.fileName(),
                    SettingsFormatter.aperture(p.aperture()),
                    SettingsFormatter.shutter(p.shutterSeconds()),
                    SettingsFormatter.iso(p.iso()),
                    SettingsFormatter.focalLength(p.focalLength())));
        }
    }
}
