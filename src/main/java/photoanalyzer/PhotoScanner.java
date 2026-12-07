package photoanalyzer;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Finds the photo files inside a folder. */
public class PhotoScanner {

    /** Returns the photo files (JPEG, HEIC, ARW) directly inside the folder, sorted by name. */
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

        // listFiles() doesn't return files in any set order, so I sort them
        // to make the report come out the same every time
        Arrays.sort(files);

        List<File> photos = new ArrayList<>();
        for (File file : files) {
            if (file.isFile() && isPhoto(file)) {
                photos.add(file);
            }
        }
        return photos;
    }

    static boolean isPhoto(File file) {
        String name = file.getName().toLowerCase();

        // Macs create hidden "._IMG_1234.JPG" files on SD cards. They end in .jpg
        // but aren't real photos, so skip anything hidden
        if (name.startsWith(".")) {
            return false;
        }
        // toLowerCase() above handles cameras that save ".JPG" in capitals.
        // .heic is the iPhone's photo format and .arw is Sony's RAW format;
        // metadata-extractor reads the settings from both the same way as a JPEG
        return name.endsWith(".jpg") || name.endsWith(".jpeg")
                || name.endsWith(".heic") || name.endsWith(".arw");
    }
}
