package photoanalyzer;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.io.File;
import java.util.List;
import java.util.concurrent.Callable;

@Command(name = "photo-analyzer",
        mixinStandardHelpOptions = true,
        version = "Photo Settings Analyzer 1.0",
        description = "Reads the camera settings saved in your photos and flags shots that are likely blurry.")
public class PhotoAnalyzerApp implements Callable<Integer> {

    @Parameters(index = "0", paramLabel = "FOLDER", description = "Folder of JPEG photos to analyze.")
    private File folder;

    @Override
    public Integer call() {
        List<File> photoFiles;
        try {
            photoFiles = new PhotoScanner().findPhotos(folder);
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            return 1;
        }
        if (photoFiles.isEmpty()) {
            System.out.println("No JPEG photos found in " + folder.getPath());
            return 0;
        }

        ExifReader reader = new ExifReader();
        for (File file : photoFiles) {
            try {
                PhotoSettings s = reader.read(file);
                if (s.hasNoSettings()) {
                    System.out.println(file.getName() + ": no camera settings found (EXIF missing)");
                } else {
                    System.out.printf("%-24s %-7s %-8s %-9s %s%n", s.fileName(),
                            SettingsFormatter.aperture(s.aperture()),
                            SettingsFormatter.shutter(s.shutterSeconds()),
                            SettingsFormatter.iso(s.iso()),
                            SettingsFormatter.focalLength(s.focalLength()));
                }
            } catch (PhotoReadException e) {
                System.out.println("Skipped: " + e.getMessage());
            }
        }
        return 0;
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new PhotoAnalyzerApp()).execute(args);
        System.exit(exitCode);
    }
}
