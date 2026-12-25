package com.muharremkonca.restclientmigration.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

@Configuration(proxyBeanMethods = false)
@SuppressWarnings("removal")
public class UserClientConfiguration {
    @Bean
    RestTemplate legacyRestTemplate() {
        return new RestTemplate();
    }

    @Bean
    RestTemplateUserClient restTemplateUserClient(
            RestTemplate legacyRestTemplate,
            @Value("${clients.user.base-url:http://localhost:8080}") String baseUrl) {
        return new RestTemplateUserClient(legacyRestTemplate, baseUrl);
    }

    @Bean
    RestClientUserClient restClientUserClient(
            RestClient.Builder builder,
            @Value("${clients.user.base-url:http://localhost:8080}") String baseUrl) {
        return new RestClientUserClient(builder.baseUrl(baseUrl).build());
    }
}
