package com.carrentz.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * General application configuration class.
 */
@Configuration
public class AppConfig {

    /**
     * Defines the RestTemplate bean required for making HTTP client calls,
     * such as interacting with the Mapbox API.
     *
     * @return A RestTemplate instance.
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
