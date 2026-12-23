package org.acme.common.webmvc;

import org.acme.common.core.web.cors.CorsProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Applies {@link CorsProperties} to Spring MVC. */
@Configuration(proxyBeanMethods = false)
class CorsConfig implements WebMvcConfigurer {

    private final CorsProperties cors;

    CorsConfig(CorsProperties cors) {
        this.cors = cors;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping(CorsProperties.PATH_PATTERN).allowedOrigins(cors.allowedOriginsArray());
    }
}
