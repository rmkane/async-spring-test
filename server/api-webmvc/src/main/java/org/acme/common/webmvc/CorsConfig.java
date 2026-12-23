package org.acme.common.webmvc;

import org.acme.common.core.web.cors.CorsProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** Applies {@link CorsProperties} to Spring MVC. */
@Slf4j
@Configuration(proxyBeanMethods = false)
@RequiredArgsConstructor
class CorsConfig implements WebMvcConfigurer {

    private final CorsProperties cors;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        log.info("CORS: allowing origins {} on {}", cors.allowedOrigins(), CorsProperties.PATH_PATTERN);
        registry.addMapping(CorsProperties.PATH_PATTERN).allowedOrigins(cors.allowedOriginsArray());
    }
}
