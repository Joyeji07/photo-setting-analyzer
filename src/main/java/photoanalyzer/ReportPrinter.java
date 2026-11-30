package photoanalyzer;

import java.util.ArrayList;
import java.util.List;

/** Builds the text report shown in the terminal. */
public class ReportPrinter {

    /** Builds the whole report as one String, so main() just has to print it. */
    public String render(String folderName, int photoCount, List<PhotoSettings> photos, List<String> skipped) {
        StringBuilder out = new StringBuilder();
        out.append("Photo Settings Analyzer\n");
        out.append("Folder: ").append(folderName).append('\n');
        out.append(String.format("Found %d photos: %d with camera settings, %d skipped%n",
                photoCount, photos.size(), skipped.size()));

        if (!photos.isEmpty()) {
            appendSummary(out, SettingsSummary.of(photos));
            appendSettingsTable(out, photos);
            appendBlurSection(out, photos);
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

    private void appendBlurSection(StringBuilder out, List<PhotoSettings> photos) {
        List<PhotoSettings> blurry = new ArrayList<>();
        int checked = 0;
        for (PhotoSettings p : photos) {
            if (BlurChecker.canCheck(p)) {
                checked++;
                if (BlurChecker.isLikelyBlurry(p)) {
                    blurry.add(p);
                }
            }
        }

        out.append(String.format("%nPossible blur (%d of %d photos checked)%n", blurry.size(), checked));
        if (blurry.isEmpty()) {
            out.append("  None. Every checked photo used a fast enough shutter speed.\n");
        }
        for (PhotoSettings p : blurry) {
            TipGenerator.Tip tip = TipGenerator.tipFor(p);
            out.append(String.format("  %s - %s at %s%n", p.fileName(),
                    SettingsFormatter.shutter(p.shutterSeconds()), effectiveFocalLabel(p)));
            out.append("    Why: ").append(tip.why()).append('\n');
            out.append("    Fix: ").append(tip.fix()).append('\n');
            SettingsRecommender.Recommendation rec = SettingsRecommender.recommend(p);
            if (rec != null) {
                out.append("    Try: ").append(describe(rec, p)).append('\n');
            }
        }

        int unchecked = photos.size() - checked;
        if (unchecked > 0) {
            out.append(String.format("  (%d photo(s) couldn't be checked: shutter speed or focal length missing)%n",
                    unchecked));
        }
    }

    static String effectiveFocalLabel(PhotoSettings p) {
        String label = SettingsFormatter.focalLength(p.effectiveFocalLength());
        // Label it so "75mm" doesn't look like it contradicts the "50mm" in the table above
        if (p.focalLength35mm() != null) {
            return label + " (35mm equiv.)";
        }
        return label;
    }

    static String describe(SettingsRecommender.Recommendation rec, PhotoSettings original) {
        if (rec.needsTripod()) {
            return "keep these settings but use a tripod. There isn't enough light for a sharp handheld shot.";
        }
        String settings = SettingsFormatter.shutter(rec.shutterSeconds()) + ", "
                + SettingsFormatter.aperture(rec.aperture()) + ", " + SettingsFormatter.iso(rec.iso());
        if (rec.aperture() < original.aperture()) {
            return settings + " (same brightness, if your lens opens to "
                    + SettingsFormatter.aperture(rec.aperture()) + ")";
        }
        return settings + " (same brightness, fast enough to avoid shake)";
    }
}
