package courseupload.exception;

/**
 * Exception thrown when an uploaded file fails validation.
 * This covers two cases:
 *   1. The file type is not in the allowed list (PDF, MP4, JPG, PNG)
 *   2. The file size exceeds the configured 25MB limit
 * Extends RuntimeException so it does not need to be declared
 * in method signatures (unchecked exception), keeping the
 * service layer clean.
 */
public class InvalidFileException extends RuntimeException{

    /**
     * Constructs the exception with a descriptive message.
     * The message is passed up to the global exception handler
     * and returned to the API caller as a readable error.
     *
     * @param message description of why the file is invalid
     */
    public InvalidFileException(String message) {
        super(message);
    }
}
