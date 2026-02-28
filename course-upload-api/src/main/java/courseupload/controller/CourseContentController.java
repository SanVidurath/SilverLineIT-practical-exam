package courseupload.controller;

import courseupload.dto.CourseContentDto;
import courseupload.exception.FileStorageException;
import courseupload.service.CourseContentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.util.List;

/**
 * REST Controller that exposes the course content upload API endpoints.
 * The controller layer is intentionally kept thin - it only handles
 * HTTP concerns such as request mapping, response building, and status codes.
 * All business logic is delegated to the service layer.
 * @ RestController combines @Controller and @ResponseBody, meaning all
 * method return values are automatically serialized to JSON.
 * @ RequestMapping sets the base URL path for all endpoints in this controller.
 * All endpoints will be prefixed with /api/v1/files.
 * Versioning the API (v1) is good practice as it allows future breaking
 * changes without disrupting existing clients.
 * @ RequiredArgsConstructor generates a constructor for the final field,
 * enabling constructor-based dependency injection of the service.
 */
@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
@Tag(name = "Course Content", description = "Endpoints for uploading and retrieving course materials")
@CrossOrigin
public class CourseContentController {

    /**
     * Service that handles all business logic for file operations.
     * Declared final for constructor injection via Lombok.
     */
    private final CourseContentService courseContentService;


    /**
     * Endpoint: POST /api/v1/files/upload
     * Accepts a multipart file upload and stores it along with its metadata.
     * Returns HTTP 200 OK with the saved file metadata as a DTO on success.
     * @param file the uploaded file from the multipart form request
     * @return ResponseEntity containing the CourseContentDto of the saved file
     */
    @Operation(
            summary = "Upload a file",
            description = "Accepts PDF, MP4, JPG, PNG formats with a maximum size of 25MB"
    )
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CourseContentDto> uploadFile(
            @RequestParam("file") MultipartFile file) {

        // Delegate to service layer and wrap result in a 200 OK response
        CourseContentDto savedFile = courseContentService.uploadFile(file);
        return ResponseEntity.ok(savedFile);
    }

    /**
     * Endpoint: GET /api/v1/files
     * Returns metadata for all uploaded files.
     * Returns HTTP 200 OK with a list of CourseContentDto objects.
     * @return ResponseEntity containing a list of all uploaded file metadata
     */
    @GetMapping
    public ResponseEntity<List<CourseContentDto>> getAllFiles() {

        // Delegate to service layer and wrap result in a 200 OK response
        List<CourseContentDto> allFiles = courseContentService.getAllFiles();
        return ResponseEntity.ok(allFiles);
    }

    /**
     * Endpoint: GET /api/v1/files/download/{fileName}
     * Streams the physical file back to the client as a downloadable resource.
     * The fileName path variable must match the unique file name stored
     * in the database (the fileUrl field in CourseContentDto).
     * Content-Disposition header is set to "attachment" which tells the
     * browser to download the file rather than attempt to display it inline.
     *
     * @param fileName the unique file name of the file to download
     * @return ResponseEntity containing the file as a streamable Resource
     * @throws FileStorageException if the file cannot be found or read
     */
    @GetMapping("/download/{fileName}")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable String fileName) {

        // Retrieve the physical file path from the service layer
        Path filePath = courseContentService.getFilePath(fileName);

        // Build a URL-based resource from the file path so Spring
        // can stream it back to the client
        Resource fileResource;
        try {
            fileResource = new UrlResource(filePath.toUri());
        } catch (MalformedURLException malformedURLException) {
            throw new FileStorageException(
                    "Could not read file: " + fileName,
                    malformedURLException
            );
        }

        // Return the file as an octet-stream (raw binary download)
        // with the Content-Disposition header set to trigger a download
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + filePath.getFileName().toString() + "\""
                )
                .body(fileResource);
    }
}
