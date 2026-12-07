package photoanalyzer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PhotoScannerTest {
    private final PhotoScanner scanner = new PhotoScanner();

    @TempDir
    Path folder;

    @Test
    void findsJpegsInAnyLetterCaseAndSortsByName() throws IOException {
        Files.createFile(folder.resolve("b.JPG"));
        Files.createFile(folder.resolve("a.jpeg"));
        Files.createFile(folder.resolve("c.jpg"));

        List<String> names = scanner.findPhotos(folder.toFile()).stream().map(File::getName).toList();

        assertEquals(List.of("a.jpeg", "b.JPG", "c.jpg"), names);
    }

    @Test
    void findsIphoneHeicAndSonyRawFiles() throws IOException {
        Files.createFile(folder.resolve("IMG_0001.HEIC"));
        Files.createFile(folder.resolve("DSC04151.ARW"));
        Files.createFile(folder.resolve("DSC04151.xmp"));

        List<String> names = scanner.findPhotos(folder.toFile()).stream().map(File::getName).toList();

        assertEquals(List.of("DSC04151.ARW", "IMG_0001.HEIC"), names);
    }

    @Test
    void ignoresNonPhotosHiddenFilesAndSubfolders() throws IOException {
        Files.createFile(folder.resolve("notes.txt"));
        Files.createFile(folder.resolve("._IMG_0001.JPG"));
        Files.createFile(folder.resolve("noextension"));
        Files.createDirectory(folder.resolve("trip.jpg"));

        assertTrue(scanner.findPhotos(folder.toFile()).isEmpty());
    }

    @Test
    void missingFolderThrowsWithClearMessage() {
        File missing = folder.resolve("nope").toFile();

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> scanner.findPhotos(missing));
        assertTrue(e.getMessage().startsWith("folder not found"));
    }

    @Test
    void passingAFileInsteadOfAFolderThrows() throws IOException {
        File file = Files.createFile(folder.resolve("photo.jpg")).toFile();

        assertThrows(IllegalArgumentException.class, () -> scanner.findPhotos(file));
    }
}
