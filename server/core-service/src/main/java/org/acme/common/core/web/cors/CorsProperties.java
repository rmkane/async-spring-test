package org.acme.common.core.web.cors;

import java.util.List;

import org.acme.common.core.web.ApiPaths;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.context.annotation.Configuration;

/**
 * CORS for the delay API, bound from {@code app.cors.*}. Each server applies it
 * with its own framework's {@code CorsRegistry}.
 *
 * @param allowedOrigins origins allowed to call the API; {@code *} allows any
 */
@ConfigurationProperties("app.cors")
public record CorsProperties(@DefaultValue("*") List<String> allowedOrigins) {

    /** Path pattern the CORS rules apply to. */
    public static final String PATH_PATTERN = ApiPaths.BASE + "/**";

    public String[] allowedOriginsArray() {
        return allowedOrigins.toArray(String[]::new);
    }

    /** Registers {@link CorsProperties} as a bean. */
    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(CorsProperties.class)
    static class Registration {
    }
}
