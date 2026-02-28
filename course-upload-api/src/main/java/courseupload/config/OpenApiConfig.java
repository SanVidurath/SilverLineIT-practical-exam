package courseupload.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for the OpenAPI (Swagger) documentation.
 * Provides metadata about the API that is displayed in the Swagger UI.
 */
@Configuration
public class OpenApiConfig {
    /**
     * Defines the OpenAPI metadata bean.
     * This is picked up by SpringDoc and displayed in the Swagger UI header.
     *
     * @return OpenAPI object containing API title, version, and description
     */
    @Bean
    public OpenAPI courseUploadOpenAPI() {
        // Build the Info object separately for readability
        Info apiInfo = new Info()
                .title("Course Content Upload API")
                .version("1.0.0")
                .description(
                        "REST API for uploading and retrieving course materials. "
                                + "Supports PDF, MP4, JPG, and PNG formats up to 25MB."
                );

        return new OpenAPI().info(apiInfo);
    }
}
