package photoanalyzer;

import java.io.File;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Finds the photo files inside a folder. */
public class PhotoScanner {
    private static final Set<String> PHOTO_EXTENSIONS = Set.of("jpg", "jpeg");

    /**
     * Lists the photos directly inside {@code folder}, sorted by file name.
     *
     * @throws IllegalArgumentException if the folder doesn't exist or isn't a folder
     */
    public List<File> findPhotos(File folder) {
        if (!folder.exists()) {
            throw new IllegalArgumentException("folder not found: " + folder.getPath());
        }
        if (!folder.isDirectory()) {
            throw new IllegalArgumentException("not a folder: " + folder.getPath());
        }

        File[] files = folder.listFiles();
        if (files == null) {
            throw new IllegalArgumentException("can't open folder (check permissions): " + folder.getPath());
        }

        // Sorting makes the report order (and tie-breaking in the summary) the same on every OS,
        // since listFiles() returns files in no guaranteed order.
        return Arrays.stream(files)
                .filter(File::isFile)
                .filter(PhotoScanner::isPhoto)
                .sorted(Comparator.comparing(File::getName))
                .toList();
    }

    static boolean isPhoto(File file) {
        String name = file.getName();
        // macOS writes hidden "._IMG_1234.JPG" companion files on USB drives and SD cards.
        // They end in .JPG but aren't images, so skip anything hidden.
        if (name.startsWith(".")) {
            return false;
        }
        int dot = name.lastIndexOf('.');
        if (dot < 0) {
            return false;
        }
        // Cameras write ".JPG" in capitals while phones and editors often use ".jpg"
        String extension = name.substring(dot + 1).toLowerCase(Locale.ROOT);
        return PHOTO_EXTENSIONS.contains(extension);
    }
}
