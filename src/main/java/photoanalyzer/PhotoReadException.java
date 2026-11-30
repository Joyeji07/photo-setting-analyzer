package photoanalyzer;

/** Thrown when a file can't be opened or isn't a readable image. */
public class PhotoReadException extends Exception {
    public PhotoReadException(String fileName, Throwable cause) {
        super(fileName + ": could not read the file (" + cause.getMessage() + ")", cause);
    }
}
