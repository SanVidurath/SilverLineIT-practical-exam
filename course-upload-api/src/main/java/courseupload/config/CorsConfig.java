package courseupload.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS (Cross-Origin Resource Sharing) configuration.
 * Browsers block requests from one origin (e.g. http://localhost:5174)
 * to a different origin (e.g. http://localhost:8080) by default as a
 * security measure. This configuration explicitly allows the React
 * frontend to communicate with the Spring Boot backend during development.
 * In production, replace the allowed origin with the actual deployed
 * frontend URL instead of localhost.
 */
@Configuration
public class CorsConfig {

    /**
     * Registers CORS mappings for the entire API.
     * @return WebMvcConfigurer with CORS rules applied
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {

            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        // Allow only the React dev server origin
                        .allowedOrigins("http://localhost:5174")
                        .allowedMethods("GET", "POST")
                        .allowedHeaders("*");
            }
        };
    }
}
