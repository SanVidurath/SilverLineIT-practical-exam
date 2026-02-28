package courseupload.model;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "course_content")
@Data               // Lombok: generates getters, setters, equals, hashCode, toString
@Builder            // Lombok: implements the Builder pattern for this class
@NoArgsConstructor  // Lombok: generates a no-arg constructor required by JPA
@AllArgsConstructor // Lombok: generates a constructor with all fields for the Builder
public class CourseContent {
    /**
     * Primary key - auto incremented by the database.
     * Using Long (wrapper) instead of long (primitive) so that
     * JPA can represent an unsaved entity with a null id.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Original name of the uploaded file.
     * nullable = false enforces a NOT NULL constraint at the database level.
     */
    @Column(name = "file_name", nullable = false)
    private String fileName;

    /**
     * MIME type of the file e.g. application/pdf, video/mp4, image/jpeg.
     * Stored to allow filtering and validation on retrieval.
     */
    @Column(name = "file_type", nullable = false, length = 50)
    private String fileType;

    /**
     * Size of the file in bytes.
     * Using Long (wrapper class) instead of long (primitive) because
     * JPA requires the ability to represent null for unsaved entities.
     * Our actual enforced limit is 25MB, configured in application.yml.
     */
    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    /**
     * Timestamp of when the file was uploaded.
     * Set automatically in the service layer before saving.
     */
    @Column(name = "upload_date", nullable = false)
    private LocalDateTime uploadDate;

    /**
     * Path or URL where the file is physically stored.
     * For local storage this will be the relative file path.
     * For AWS S3 this would be the S3 object URL or key.
     */
    @Column(name = "file_url", nullable = false, columnDefinition = "TEXT")
    private String fileUrl;
}





