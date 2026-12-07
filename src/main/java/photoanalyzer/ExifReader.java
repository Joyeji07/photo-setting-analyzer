package photoanalyzer;

import com.drew.imaging.ImageMetadataReader;
import com.drew.imaging.ImageProcessingException;
import com.drew.metadata.Directory;
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.ExifSubIFDDirectory;

import java.io.File;
import java.io.IOException;

/** Reads aperture, shutter speed, ISO, and focal length from a photo's EXIF data. */
public class ExifReader {

    /** Reads one photo's settings. Throws PhotoReadException if the file isn't an image. */
    public PhotoSettings read(File photo) throws PhotoReadException {
        Metadata metadata;
        try {
            metadata = ImageMetadataReader.readMetadata(photo);
        } catch (ImageProcessingException | IOException e) {
            throw new PhotoReadException(photo.getName(), e);
        }

        // The settings are in an EXIF "SubIFD" section. Sony RAW (.ARW) files have two of them,
        // and the first one only describes the raw image data, so I use the one that actually
        // has a shutter speed. I found this by testing on my own camera's RAW files.
        ExifSubIFDDirectory exif = metadata.getFirstDirectoryOfType(ExifSubIFDDirectory.class);
        for (ExifSubIFDDirectory section : metadata.getDirectoriesOfType(ExifSubIFDDirectory.class)) {
            if (section.containsTag(ExifSubIFDDirectory.TAG_EXPOSURE_TIME)) {
                exif = section;
                break;
            }
        }
        // Screenshots don't have this section at all, which isn't an error,
        // so return empty settings instead of crashing
        if (exif == null) {
            return PhotoSettings.empty(photo.getName());
        }

        Integer iso = exif.getInteger(ExifSubIFDDirectory.TAG_ISO_EQUIVALENT);
        return new PhotoSettings(
                photo.getName(),
                positiveDouble(exif, ExifSubIFDDirectory.TAG_FNUMBER),
                positiveDouble(exif, ExifSubIFDDirectory.TAG_EXPOSURE_TIME),
                (iso != null && iso > 0) ? iso : null,
                positiveDouble(exif, ExifSubIFDDirectory.TAG_FOCAL_LENGTH),
                positiveDouble(exif, ExifSubIFDDirectory.TAG_35MM_FILM_EQUIV_FOCAL_LENGTH));
    }

    private static Double positiveDouble(Directory directory, int tag) {
        // getDoubleObject returns null if the tag is missing (getDouble would throw).
        // I also treat 0 as missing: manual lenses save f/0 and 0mm, and a 0mm
        // focal length would make the blur math divide by zero
        Double value = directory.getDoubleObject(tag);
        return (value != null && value > 0) ? value : null;
    }
}
