package org.acme.common.core.web.openapi;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * API metadata, bound from {@code app.openapi.*} in each server's application.yml.
 *
 * @param title       API title shown in Swagger UI
 * @param description API description (Markdown)
 * @param version     API version; the servers fill it from the Maven project version
 */
@ConfigurationProperties("app.openapi")
public record OpenApiProperties(
        @DefaultValue("Delay API") String title,
        @DefaultValue("") String description,
        @DefaultValue("dev") String version) {
}
