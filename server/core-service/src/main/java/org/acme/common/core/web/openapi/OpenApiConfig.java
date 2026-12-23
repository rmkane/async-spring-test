package org.acme.common.core.web.openapi;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.tags.Tag;

/**
 * API metadata for both servers. Each server sets its own title and
 * description in application.yml under {@code app.openapi}.
 */
@Configuration(proxyBeanMethods = false)
public class OpenApiConfig {

    @Bean
    OpenAPI delayOpenApi(
            @Value("${app.openapi.title:${spring.application.name}}") String title,
            @Value("${app.openapi.description:}") String description,
            @Value("${app.openapi.version:dev}") String version) {
        return new OpenAPI()
                .info(new Info().title(title).description(description).version(version))
                .addTagsItem(new Tag().name(ApiDocs.DELAY_TAG).description(ApiDocs.DELAY_TAG_DESCRIPTION));
    }
}
