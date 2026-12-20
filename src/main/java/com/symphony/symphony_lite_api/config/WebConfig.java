package com.symphony.symphony_lite_api.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;
import java.time.Duration;

/**
 * Serves the built web from classpath:/static (the image copies it there) when there is no nginx in front,
 * as on Render. A path outside /api with no file of its own gets index.html, so the web's router resolves it.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private static final String INDEX = "index.html";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // REQ-WEB-006: the built files carry a hash of their content in the name, so they never change.
        registry.addResourceHandler("/assets/**")
                .addResourceLocations("classpath:/static/assets/")
                .setCacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable())
                .resourceChain(false);
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                // No resource cache: every unknown path resolves to index.html, so a cache keyed by path would grow without limit.
                .resourceChain(false)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String resourcePath, Resource location) throws IOException {
                        Resource file = location.createRelative(resourcePath);
                        if (file.exists() && file.isReadable()) {
                            return file;
                        }
                        if (resourcePath.startsWith("api/")) {
                            return null;
                        }
                        Resource index = location.createRelative(INDEX);
                        return index.exists() && index.isReadable() ? index : null;
                    }
                });
    }
}
