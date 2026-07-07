package com.alumni.system.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

/**
 * Maps the {@code /uploads/**} URL pattern to the actual {@code app.upload.dir}
 * directory on disk. Without this, files written by {@code FileStorageService}
 * (profile pictures, resumes, event banners) are saved correctly but every
 * URL pointing at them returns 404 — Spring Boot does not serve arbitrary
 * filesystem directories as static resources unless explicitly configured.
 * <p>
 * Note: with {@code server.servlet.context-path=/api} configured, the
 * effective public URL is actually {@code /api/uploads/...}. The security
 * rules in {@link SecurityConfig} for {@code /uploads/profile-pictures/**}
 * and {@code /uploads/event-banners/**} apply to the path *after* the
 * context path is stripped, which Spring Security handles automatically —
 * no extra adjustment needed there.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String absoluteUploadPath = Paths.get(uploadDir).toAbsolutePath().normalize().toString();

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + absoluteUploadPath + "/");
    }
}
