package photoanalyzer;

/**
 * The camera settings saved in one photo.
 * I used Double/Integer instead of double/int so a missing value can be null
 * (screenshots and edited photos often have no settings saved), which is different from 0.
 */
public record PhotoSettings(
        String fileName,
        Double aperture,          // f-number, e.g. 2.8 means f/2.8
        Double shutterSeconds,    // e.g. 0.004 means 1/250s
        Integer iso,
        Double focalLength,       // real focal length in mm
        Double focalLength35mm) { // 35mm-equivalent focal length, if the camera saved it

    /** Creates a record for a photo that has no camera settings at all. */
    public static PhotoSettings empty(String fileName) {
        return new PhotoSettings(fileName, null, null, null, null, null);
    }

    /** True when none of the four main settings were found. */
    public boolean hasNoSettings() {
        return aperture == null && shutterSeconds == null && iso == null && focalLength == null;
    }

    /** The focal length to use for the blur rule. */
    public Double effectiveFocalLength() {
        // Use the 35mm equivalent when we have it, because small sensors make shake worse.
        // An iPhone lens is really about 5mm, which would say 1/5s is safe (it isn't).
        // Its 35mm equivalent is about 26mm, which gives the realistic 1/26s.
        if (focalLength35mm != null) {
            return focalLength35mm;
        }
        return focalLength;
    }
}
