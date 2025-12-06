// com.example.musiclibrary.admin.config.RestClientConfig
package com.example.musiclibrary.admin.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.DefaultResponseErrorHandler;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;

@Configuration
public class RestClientConfig {

    @Bean
    public RestTemplate restTemplate() {

        RestTemplate restTemplate = new RestTemplate();

        restTemplate.setErrorHandler(new DefaultResponseErrorHandler() {

            @Override
            public boolean hasError(ClientHttpResponse response) throws IOException {
                // Treat 404 as NON-ERROR
                if (response.getStatusCode() == HttpStatus.NOT_FOUND) {
                    return false;
                }
                return super.hasError(response);
            }

            @Override
            public void handleError(ClientHttpResponse response) throws IOException {
                // Suppress ONLY 404
                if (response.getStatusCode() == HttpStatus.NOT_FOUND) {
                    System.out.println("INFO: Song-service returned 404 (Song not found)");
                    return;
                }
                // All other errors behave normally
                super.handleError(response);
            }
        });

        return restTemplate;
    }
}

