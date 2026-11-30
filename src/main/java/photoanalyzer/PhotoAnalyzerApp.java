package photoanalyzer;

import java.io.File;

public class PhotoAnalyzerApp {
    public static void main(String[] args) {
        ExifReader reader = new ExifReader();

        // Still hardcoded: one normal photo, one with no EXIF, and one that isn't a real image
        String[] photos = {"beach_sunset.jpg", "screenshot_no_exif.jpg", "broken.jpg"};
        for (String name : photos) {
            try {
                PhotoSettings settings = reader.read(new File("sample-photos", name));
                if (settings.hasNoSettings()) {
                    System.out.println(name + ": no camera settings found (EXIF missing)");
                } else {
                    System.out.println(settings);
                }
            } catch (PhotoReadException e) {
                System.out.println("Skipped: " + e.getMessage());
            }
        }
    }
}
