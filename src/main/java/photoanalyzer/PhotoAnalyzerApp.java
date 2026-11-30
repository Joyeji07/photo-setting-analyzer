package photoanalyzer;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.io.File;
import java.util.ArrayList;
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

        // One bad file shouldn't stop the whole folder, so problems are collected and reported at the end
        ExifReader reader = new ExifReader();
        List<PhotoSettings> photos = new ArrayList<>();
        List<String> skipped = new ArrayList<>();
        for (File file : photoFiles) {
            try {
                PhotoSettings settings = reader.read(file);
                if (settings.hasNoSettings()) {
                    skipped.add(file.getName() + ": no camera settings found (EXIF missing)");
                } else {
                    photos.add(settings);
                }
            } catch (PhotoReadException e) {
                skipped.add(e.getMessage());
            }
        }

        System.out.print(new ReportPrinter().render(folder.getPath(), photoFiles.size(), photos, skipped));
        return 0;
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new PhotoAnalyzerApp()).execute(args);
        System.exit(exitCode);
    }
}
