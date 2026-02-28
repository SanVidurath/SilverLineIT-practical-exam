package courseupload.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Data Transfer Object (DTO) for CourseContent.
 * The DTO pattern ensures we never expose the raw database entity
 * directly over the API. This gives us control over what fields
 * are visible to the outside world and allows the internal model
 * to change without affecting the API contract.
 * For example, if we later add sensitive internal fields to the
 * CourseContent entity, they will not leak into API responses
 * because we control exactly what goes into this DTO.
 */
@Data
@Builder
public class CourseContentDto {
    /**
     * Unique identifier of the uploaded file record.
     * Using Long (wrapper) to allow null representation
     * for clarity and consistency with the entity.
     */
    private Long id;

    /**
     * Original name of the uploaded file.
     */
    private String fileName;

    /**
     * MIME type of the file e.g. application/pdf, video/mp4, image/jpeg.
     */
    private String fileType;

    /**
     * Size of the file in bytes.
     * Using Long (wrapper class) instead of long (primitive) because
     * we want to allow null representation for consistency with the entity.
     */
    private Long fileSize;

    /**
     * Timestamp of when the file was uploaded.
     */
    private LocalDateTime uploadDate;

    /**
     * URL or path that can be used to retrieve the file.
     * For local storage this will be the download endpoint URL.
     * For AWS S3 this would be the pre-signed URL.
     */
    private String fileUrl;
}
