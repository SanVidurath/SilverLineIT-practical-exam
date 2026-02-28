package courseupload;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Course Upload API Spring Boot application.
 * @ SpringBootApplication is a convenience annotation that combines:
 *   - @Configuration     : marks this as a source of Spring bean definitions
 *   - @EnableAutoConfiguration : tells Spring Boot to autoconfigure beans
 *                                based on the dependencies on the classpath
 *   - @ComponentScan     : tells Spring to scan this package and all
 *                          sub-packages for components, services,
 *                          repositories, and controllers
 * All our packages (controller, service, repository etc.) are sub-packages
 * of "course-upload", so they will all be picked up automatically.
 */
@SpringBootApplication
public class CourseUploadApplication {
    /**
     * Main method that bootstraps the Spring Boot application.
     *
     * @param args command line arguments passed at startup
     */
    public static void main(String[] args) {
        SpringApplication.run(CourseUploadApplication.class, args);
    }
}
