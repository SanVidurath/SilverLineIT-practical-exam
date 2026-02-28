package courseupload.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Global exception handler for the entire application.
 * Uses the @RestControllerAdvice annotation which is a combination of
 * @ControllerAdvice and @ResponseBody. This means every exception thrown
 * from any controller will be intercepted here and returned as a
 * structured JSON response instead of a raw Spring error page.
 * This follows the Single Responsibility Principle - exception handling
 * is centralized in one place rather than scattered across controllers.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends RuntimeException {
  /**
   * Builds a structured error response map to return as JSON.
   * Extracted as a separate method to avoid repeating the same
   * map-building logic in every handler (DRY principle).
   * Written as a separate method rather than inlined for
   * readability and reusability.
   *
   * @param status  the HTTP status to return
   * @param message the error message to include in the response
   * @return a map representing the error response body
   */
  private Map<String, Object> buildErrorResponse(HttpStatus status, String message) {
    // LinkedHashMap preserves insertion order in the JSON response
    Map<String, Object> errorResponse = new LinkedHashMap<>();
    errorResponse.put("timestamp", LocalDateTime.now().toString());
    errorResponse.put("status", status.value());
    errorResponse.put("error", status.getReasonPhrase());
    errorResponse.put("message", message);
    return errorResponse;
  }

  /**
   * Handles InvalidFileException - thrown when file type or size is invalid.
   * Returns HTTP 400 Bad Request since this is a client-side input error.
   *
   * @param exception the thrown InvalidFileException
   * @return structured JSON error response with 400 status
   */
  @ExceptionHandler(InvalidFileException.class)
  public ResponseEntity<Map<String, Object>> handleInvalidFileException(
          InvalidFileException exception) {

    Map<String, Object> errorResponse = buildErrorResponse(
            HttpStatus.BAD_REQUEST,
            exception.getMessage()
    );

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
  }

  /**
   * Handles FileStorageException - thrown when file cannot be saved or read.
   * Returns HTTP 500 Internal Server Error since this is a server-side problem.
   *
   * @param exception the thrown FileStorageException
   * @return structured JSON error response with 500 status
   */
  @ExceptionHandler(FileStorageException.class)
  public ResponseEntity<Map<String, Object>> handleFileStorageException(
          FileStorageException exception) {

    Map<String, Object> errorResponse = buildErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            exception.getMessage()
    );

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
  }

  /**
   * Handles MaxUploadSizeExceededException - thrown automatically by Spring
   * when the uploaded file exceeds the limit set in application.yml.
   * Returns HTTP 400 Bad Request.
   *
   * @param exception the thrown MaxUploadSizeExceededException
   * @return structured JSON error response with 400 status
   */
  @ExceptionHandler(MaxUploadSizeExceededException.class)
  public ResponseEntity<Map<String, Object>> handleMaxUploadSizeExceededException(
          MaxUploadSizeExceededException exception) {

    // Providing a friendly message instead of the raw Spring exception message
    String friendlyMessage = "File size exceeds the maximum allowed limit of 25MB.";

    Map<String, Object> errorResponse = buildErrorResponse(
            HttpStatus.BAD_REQUEST,
            friendlyMessage
    );

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
  }

  /**
   * Catch-all handler for any unexpected exceptions not handled above.
   * Returns HTTP 500 Internal Server Error.
   *
   * @param exception the thrown Exception
   * @return structured JSON error response with 500 status
   */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<Map<String, Object>> handleGenericException(
          Exception exception) {

    Map<String, Object> errorResponse = buildErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "An unexpected error occurred. Please try again later."
    );

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
  }
}
