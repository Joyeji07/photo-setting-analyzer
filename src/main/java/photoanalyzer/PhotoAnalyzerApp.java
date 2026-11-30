package photoanalyzer;

import com.drew.imaging.ImageMetadataReader;
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.ExifSubIFDDirectory;

import java.io.File;

public class PhotoAnalyzerApp {
    public static void main(String[] args) throws Exception {
        // Hardcoded for now: get reading one photo working before handling whole folders
        File photo = new File("sample-photos/beach_sunset.jpg");
        Metadata metadata = ImageMetadataReader.readMetadata(photo);

        // The camera settings live in the EXIF "SubIFD" directory, not the main EXIF directory
        ExifSubIFDDirectory exif = metadata.getFirstDirectoryOfType(ExifSubIFDDirectory.class);

        System.out.println("File:          " + photo.getName());
        System.out.println("Aperture:      " + exif.getDescription(ExifSubIFDDirectory.TAG_FNUMBER));
        System.out.println("Shutter speed: " + exif.getDescription(ExifSubIFDDirectory.TAG_EXPOSURE_TIME));
        System.out.println("ISO:           " + exif.getDescription(ExifSubIFDDirectory.TAG_ISO_EQUIVALENT));
        System.out.println("Focal length:  " + exif.getDescription(ExifSubIFDDirectory.TAG_FOCAL_LENGTH));
    }
}
