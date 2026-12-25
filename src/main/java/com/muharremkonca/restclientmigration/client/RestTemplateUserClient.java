package com.muharremkonca.restclientmigration.client;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;

import java.util.List;

/** Legacy implementation retained as a migration baseline. */
@SuppressWarnings("removal")
public class RestTemplateUserClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public RestTemplateUserClient(RestTemplate restTemplate, String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public User getUser(long id) {
        return restTemplate.getForObject(baseUrl + "/users/{id}", User.class, id);
    }

    public User createUser(User user) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.postForObject(
                baseUrl + "/users", new HttpEntity<>(user, headers), User.class);
    }

    public User getUserWithCorrelationId(long id, String correlationId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.set("X-Correlation-Id", correlationId);
        return restTemplate.exchange(
                baseUrl + "/users/{id}", HttpMethod.GET,
                new HttpEntity<>(headers), User.class, id).getBody();
    }
}
