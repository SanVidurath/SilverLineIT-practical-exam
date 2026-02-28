package courseupload.config;

import courseupload.exception.FileStorageException;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Configuration class responsible for setting up the local file storage directory.
 * @Configuration tells Spring to process this class during application startup.
 * The upload directory is created here if it does not already exist, so the
 * service layer can assume the directory is always ready to use.
 * This follows the Separation of Concerns principle - storage setup logic
 * lives here rather than being scattered across the service layer.
 */
@Getter
@Configuration
public class FileStorageConfig {
    /**
     * The resolved absolute path of the upload directory.
     * Stored as a field rather than recomputed on every request,
     * written this way for readability and to avoid redundant I/O.
     * -- GETTER --
     *  Returns the resolved absolute upload directory path.
     *  Used by the service layer to build file storage paths.
     *  Return the absolute Path of the upload directory
     */
    private final Path uploadPath;

    /**
     * Constructor reads the upload directory value from application.yml
     * and resolves it to an absolute path on the file system.
     * @Value injects the value of file.upload-dir from application.yml.
     * If the property is missing, Spring will fail fast at startup
     * with a clear error rather than failing silently at runtime.
     * @param uploadDir the relative directory path from application.yml
     * @throws FileStorageException if the directory cannot be created
     */
    public FileStorageConfig(@Value("${file.upload-dir}") String uploadDir) {
        // Resolve the relative path to an absolute path based on
        // the current working directory of the running application
        this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();

        try {
            // Create the directory and any missing parent directories.
            // If the directory already exists, this does nothing.
            Files.createDirectories(this.uploadPath);
        } catch (Exception exception) {
            throw new FileStorageException(
                    "Could not create the upload directory at: "
                            + this.uploadPath
                            + ". Please check file system permissions.",
                    exception
            );
        }
    }

}
