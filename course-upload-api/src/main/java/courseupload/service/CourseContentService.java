package courseupload.service;

import courseupload.config.FileStorageConfig;
import courseupload.dto.CourseContentDto;
import courseupload.exception.FileStorageException;
import courseupload.exception.InvalidFileException;
import courseupload.model.CourseContent;
import courseupload.repository.CourseContentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service layer for course content upload operations.
 * This class contains all business logic and sits between the controller
 * and the repository. The controller handles HTTP concerns, this class
 * handles application logic, and the repository handles database access.
 * @ Service marks this as a Spring-managed service bean.
 * @ RequiredArgsConstructor is a Lombok annotation that generates a constructor
 * for all final fields, which Spring uses for dependency injection.
 * This is preferred over @Autowired on fields as it makes dependencies
 * explicit and allows for easier unit testing.
 */
@Service
@RequiredArgsConstructor
public class CourseContentService {
    /**
     * Repository for database operations on CourseContent records.
     * Declared final so Lombok generates it in the constructor
     * for Spring to inject (constructor injection pattern).
     */
    private final CourseContentRepository courseContentRepository;

    /**
     * Configuration bean that provides the upload directory path.
     * Declared final for the same reason as above.
     */
    private final FileStorageConfig fileStorageConfig;

    /**
     * Set of allowed MIME types for uploaded files.
     * Using a Set for O(1) lookup performance.
     * Declared as a constant (static final) since it never changes
     * and is shared across all instances of this class.
     */
    private static final Set<String> ALLOWED_FILE_TYPES = Set.of(
            "application/pdf",
            "video/mp4",
            "image/jpeg",
            "image/png"
    );

    /**
     * Maximum allowed file size in bytes.
     * 25MB = 25 * 1024 * 1024 bytes.
     * Declared as a constant for readability and to avoid magic numbers.
     */
    private static final long MAX_FILE_SIZE_BYTES = 25L * 1024L * 1024L;

    /**
     * Validates, stores, and saves metadata for an uploaded file.
     * Steps:
     *   1. Validate file type and size
     *   2. Generate a unique file name to prevent collisions
     *   3. Copy the file to local storage
     *   4. Save metadata to the database
     *   5. Return a DTO representing the saved record
     *
     * @param file the uploaded multipart file from the HTTP request
     * @return CourseContentDto containing the saved file metadata
     * @throws InvalidFileException  if the file type or size is invalid
     * @throws FileStorageException  if the file cannot be written to disk
     */
    public CourseContentDto uploadFile(MultipartFile file) {
        // Step 1: Validate the file before doing anything else
        validateFile(file);

        // Step 2: Generate a unique file name using UUID to prevent
        // name collisions when two files have the same original name.
        // Written as a separate variable for readability.
        String originalFileName = file.getOriginalFilename();
        String uniqueFileName = UUID.randomUUID()
                + "_"
                + originalFileName;

        // Step 3: Resolve the full target path where the file will be stored
        Path targetPath = fileStorageConfig.getUploadPath().resolve(uniqueFileName);

        try {
            // Copy the file to the target path.
            // REPLACE_EXISTING ensures no failure if a file with the same name
            // somehow already exists (extra safety with UUID).
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ioException) {
            throw new FileStorageException(
                    "Could not store file: " + originalFileName + ". Please try again.",
                    ioException
            );
        }

        // Step 4: Build and save the CourseContent entity using the Builder pattern.
        // The Builder pattern is used here instead of a constructor because it makes
        // the field assignments explicit and readable, especially with many fields.
        CourseContent courseContent = CourseContent.builder()
                .fileName(originalFileName)
                .fileType(file.getContentType())
                .fileSize(file.getSize())
                .uploadDate(LocalDateTime.now())
                .fileUrl(uniqueFileName)
                .build();

        // Persist the entity to the database via the repository
        CourseContent savedCourseContent = courseContentRepository.save(courseContent);

        // Step 5: Map the saved entity to a DTO and return it.
        // We never return the raw entity from the service layer.
        return mapToDto(savedCourseContent);
    }

    /**
     * Retrieves metadata for all uploaded files.
     * @return list of CourseContentDto representing all uploaded files
     */
    public List<CourseContentDto> getAllFiles() {
        // Fetch all records from the database and map each to a DTO
        return courseContentRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves the physical file from local storage by its unique file name.
     * Used by the controller to stream the file back to the client for download.
     * @param fileName the unique file name stored in the database
     * @return the resolved Path to the physical file
     * @throws FileStorageException if the file does not exist on disk
     */
    public Path getFilePath(String fileName) {
        // Resolve the full path from the upload directory and the file name
        Path filePath = fileStorageConfig.getUploadPath().resolve(fileName).normalize();

        if (!Files.exists(filePath)) {
            throw new FileStorageException(
                    "File not found: " + fileName
            );
        }

        return filePath;
    }

    /**
     * Validates the uploaded file for type and size constraints.
     * Extracted as a private method to keep uploadFile() clean and readable.
     * @param file the multipart file to validate
     * @throws InvalidFileException if the file type or size is not allowed
     */
    private void validateFile(MultipartFile file) {
        // Check if the file is empty
        if (file.isEmpty()) {
            throw new InvalidFileException("Cannot upload an empty file.");
        }

        // Retrieve the MIME type reported by the client.
        // Written as a separate variable for readability.
        String fileContentType = file.getContentType();

        // Validate the file type against the allowed set
        if (fileContentType == null || !ALLOWED_FILE_TYPES.contains(fileContentType)) {
            throw new InvalidFileException(
                    "Invalid file type: " + fileContentType
                            + ". Allowed types are PDF, MP4, JPG, and PNG."
            );
        }

        // Validate the file size against the maximum allowed limit
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new InvalidFileException(
                    "File size exceeds the maximum allowed limit of 25MB."
            );
        }
    }

    /**
     * Maps a CourseContent entity to a CourseContentDto.
     * Extracted as a private method to avoid repeating the mapping
     * logic in getAllFiles() and uploadFile().
     * This is a simple manual mapping. For larger projects a mapping
     * library such as MapStruct would be used instead.
     * @param courseContent the entity to map
     * @return the mapped CourseContentDto
     */
    private CourseContentDto mapToDto(CourseContent courseContent) {
        return CourseContentDto.builder()
                .id(courseContent.getId())
                .fileName(courseContent.getFileName())
                .fileType(courseContent.getFileType())
                .fileSize(courseContent.getFileSize())
                .uploadDate(courseContent.getUploadDate())
                .fileUrl(courseContent.getFileUrl())
                .build();
    }
}
