package photoanalyzer;

/**
 * The camera settings saved in one photo's EXIF data.
 *
 * <p>Every setting is a wrapper type (Double/Integer) instead of a primitive so it can be
 * {@code null}. Screenshots, edited exports, and photos sent through messaging apps often have
 * some or all of their EXIF data stripped, and "unknown" must not be confused with 0.
 *
 * @param fileName        the photo's file name
 * @param aperture        f-number, e.g. 2.8 means f/2.8
 * @param shutterSeconds  exposure time in seconds, e.g. 0.004 means 1/250s
 * @param iso             ISO sensitivity
 * @param focalLength     the lens's real focal length in millimeters
 * @param focalLength35mm the 35mm-equivalent focal length, if the camera recorded it
 */
public record PhotoSettings(
        String fileName,
        Double aperture,
        Double shutterSeconds,
        Integer iso,
        Double focalLength,
        Double focalLength35mm) {

    /** Creates a record for a photo that has no camera settings at all. */
    public static PhotoSettings empty(String fileName) {
        return new PhotoSettings(fileName, null, null, null, null, null);
    }

    /** True when none of the four main settings were found. */
    public boolean hasNoSettings() {
        return aperture == null && shutterSeconds == null && iso == null && focalLength == null;
    }

    /**
     * The focal length to use for shake/blur math.
     *
     * <p>Prefers the 35mm-equivalent value because a smaller sensor magnifies hand shake.
     * An iPhone's main lens is about 5mm, so using the real value would claim 1/5s is safe
     * handheld, which is wrong; its 35mm equivalent (about 26mm) gives the realistic 1/26s.
     */
    public Double effectiveFocalLength() {
        return focalLength35mm != null ? focalLength35mm : focalLength;
    }
}
