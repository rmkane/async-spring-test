package org.acme.common.webflux;

import org.acme.common.core.web.cors.CorsProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.config.CorsRegistry;
import org.springframework.web.reactive.config.WebFluxConfigurer;

/** Applies {@link CorsProperties} to Spring WebFlux. */
@Configuration(proxyBeanMethods = false)
class CorsConfig implements WebFluxConfigurer {

    private final CorsProperties cors;

    CorsConfig(CorsProperties cors) {
        this.cors = cors;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping(CorsProperties.PATH_PATTERN).allowedOrigins(cors.allowedOriginsArray());
    }
}
