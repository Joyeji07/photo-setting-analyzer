package photoanalyzer;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SettingsSummaryTest {

    private static PhotoSettings photo(String name, Double aperture, Double shutter, Integer iso, Double focal) {
        return new PhotoSettings(name, aperture, shutter, iso, focal, null);
    }

    @Test
    void findsMostUsedValueOfEachSetting() {
        List<PhotoSettings> photos = List.of(
                photo("a.jpg", 8.0, 1.0 / 500, 100, 24.0),
                photo("b.jpg", 2.8, 1.0 / 60, 100, 50.0),
                photo("c.jpg", 8.0, 1.0 / 500, 400, 24.0));

        SettingsSummary summary = SettingsSummary.of(photos);

        assertEquals(new SettingsSummary.ValueCount("f/8", 2), summary.aperture());
        assertEquals(new SettingsSummary.ValueCount("1/500s", 2), summary.shutter());
        assertEquals(new SettingsSummary.ValueCount("ISO 100", 2), summary.iso());
        assertEquals(new SettingsSummary.ValueCount("24mm", 2), summary.focalLength());
    }

    @Test
    void slightlyDifferentRawValuesForTheSameShutterSpeedAreCountedTogether() {
        List<PhotoSettings> photos = List.of(
                photo("a.jpg", null, 0.016666, null, null),
                photo("b.jpg", null, 0.0167, null, null));

        assertEquals(new SettingsSummary.ValueCount("1/60s", 2), SettingsSummary.of(photos).shutter());
    }

    @Test
    void missingValuesAreIgnoredAndAllMissingGivesNull() {
        List<PhotoSettings> photos = List.of(
                photo("a.jpg", null, null, 200, null),
                photo("b.jpg", null, null, null, null));

        SettingsSummary summary = SettingsSummary.of(photos);

        assertEquals(new SettingsSummary.ValueCount("ISO 200", 1), summary.iso());
        assertNull(summary.aperture());
    }

    @Test
    void tieGoesToTheValueSeenFirst() {
        List<PhotoSettings> photos = List.of(
                photo("a.jpg", 4.0, null, null, null),
                photo("b.jpg", 2.0, null, null, null));

        assertEquals("f/4", SettingsSummary.of(photos).aperture().value());
    }
}
