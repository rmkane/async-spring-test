package org.acme.common.webflux;

import org.acme.common.core.web.cors.CorsProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.config.CorsRegistry;
import org.springframework.web.reactive.config.WebFluxConfigurer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** Applies {@link CorsProperties} to Spring WebFlux. */
@Slf4j
@Configuration(proxyBeanMethods = false)
@RequiredArgsConstructor
class CorsConfig implements WebFluxConfigurer {

    private final CorsProperties cors;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        log.info("CORS: allowing origins {} on {}", cors.allowedOrigins(), CorsProperties.PATH_PATTERN);
        registry.addMapping(CorsProperties.PATH_PATTERN).allowedOrigins(cors.allowedOriginsArray());
    }
}
