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

    /**
     * Reads one photo's settings.
     *
     * @return the settings; individual values are null when the photo doesn't record them
     * @throws PhotoReadException if the file can't be opened or isn't an image
     */
    public PhotoSettings read(File photo) throws PhotoReadException {
        Metadata metadata;
        try {
            metadata = ImageMetadataReader.readMetadata(photo);
        } catch (ImageProcessingException | IOException e) {
            throw new PhotoReadException(photo.getName(), e);
        }

        // Exposure settings live in the EXIF "SubIFD" directory. A valid image with no EXIF
        // (e.g. a screenshot) simply doesn't have one, which is not an error.
        ExifSubIFDDirectory exif = metadata.getFirstDirectoryOfType(ExifSubIFDDirectory.class);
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

    /**
     * Returns the tag as a double, or null if it's missing or not positive.
     *
     * <p>Zero counts as missing: manual or adapted lenses have no electronic contacts, so the
     * camera writes f/0 and 0mm. Treating those as real values would break the blur math
     * (dividing by a 0mm focal length).
     */
    private static Double positiveDouble(Directory directory, int tag) {
        // getDoubleObject returns null for a missing tag, while getDouble() would throw
        Double value = directory.getDoubleObject(tag);
        return (value != null && value > 0) ? value : null;
    }
}
