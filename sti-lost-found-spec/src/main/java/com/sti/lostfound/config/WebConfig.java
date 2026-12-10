package com.sti.lostfound.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Makes the uploaded item photos reachable at /uploads/... in the browser.
 * The files themselves are stored in ./data/uploads.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /** Maps the URL /uploads/** to the folder where photos are saved. */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:./data/uploads/");
    }
}
