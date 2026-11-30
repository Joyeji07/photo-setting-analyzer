package photoanalyzer;

import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExifReaderTest {
    private final ExifReader reader = new ExifReader();

    @Test
    void readsAllFourSettingsFromSamplePhoto() throws PhotoReadException {
        PhotoSettings s = reader.read(new File("sample-photos/beach_sunset.jpg"));

        assertEquals(8.0, s.aperture(), 0.001);
        assertEquals(1.0 / 500, s.shutterSeconds(), 1e-9);
        assertEquals(100, s.iso());
        assertEquals(24.0, s.focalLength(), 0.001);
        assertEquals(36.0, s.focalLength35mm(), 0.001);
    }

    @Test
    void photoWithoutExifReturnsEmptySettingsInsteadOfCrashing() throws PhotoReadException {
        PhotoSettings s = reader.read(new File("sample-photos/screenshot_no_exif.jpg"));

        assertTrue(s.hasNoSettings());
    }

    @Test
    void fileThatIsNotAnImageThrowsPhotoReadException() {
        assertThrows(PhotoReadException.class,
                () -> reader.read(new File("sample-photos/broken.jpg")));
    }

    @Test
    void missingFileThrowsPhotoReadException() {
        assertThrows(PhotoReadException.class,
                () -> reader.read(new File("sample-photos/does_not_exist.jpg")));
    }
}
