package photoanalyzer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SettingsFormatterTest {

    @Test
    void formatsApertureWithoutTrailingZero() {
        assertEquals("f/8", SettingsFormatter.aperture(8.0));
        assertEquals("f/2.8", SettingsFormatter.aperture(2.8));
    }

    @Test
    void formatsFastShutterAsFractionAndSlowShutterAsSeconds() {
        assertEquals("1/250s", SettingsFormatter.shutter(1.0 / 250));
        assertEquals("1/3s", SettingsFormatter.shutter(0.333));
        assertEquals("2s", SettingsFormatter.shutter(2.0));
        assertEquals("1.3s", SettingsFormatter.shutter(1.3));
    }

    @Test
    void formatsIsoAndFocalLength() {
        assertEquals("ISO 800", SettingsFormatter.iso(800));
        assertEquals("50mm", SettingsFormatter.focalLength(50.0));
        assertEquals("5.1mm", SettingsFormatter.focalLength(5.1));
    }

    @Test
    void missingValuesShowADash() {
        assertEquals("-", SettingsFormatter.aperture(null));
        assertEquals("-", SettingsFormatter.shutter(null));
        assertEquals("-", SettingsFormatter.iso(null));
        assertEquals("-", SettingsFormatter.focalLength(null));
    }
}
