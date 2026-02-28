package courseupload.exception;

/**
 * Exception thrown when a file cannot be stored or retrieved
 * from the local file system.
 * Separating this from InvalidFileException keeps the error
 * causes distinct - one is a user input problem, the other
 * is a server-side storage problem.
 * Extends RuntimeException for the same reason as InvalidFileException.
 */
public class FileStorageException extends RuntimeException {

    /**
     * Constructs the exception with a descriptive message.
     *
     * @param message description of the storage failure
     */
    public FileStorageException(String message) {
        super(message);
    }


    /**
     * Constructs the exception with a message and the original cause.
     * Use this when wrapping a lower-level exception (e.g. IOException)
     * so the full stack trace is preserved for debugging.
     *
     * @param message description of the storage failure
     * @param cause   the original exception that caused this failure
     */
    public FileStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
