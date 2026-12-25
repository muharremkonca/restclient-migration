package com.example.client;

import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

public class RestClientUserClient {
    private final RestClient http;

    public RestClientUserClient(RestClient http) {
        this.http = http;
    }

    public User getUser(long id) {
        return http.get().uri("/users/{id}", id)
                .retrieve().body(User.class);
    }

    public User createUser(User user) {
        return http.post().uri("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .body(user).retrieve().body(User.class);
    }

    public User getUserWithCorrelationId(long id, String correlationId) {
        return http.get().uri("/users/{id}", id)
                .accept(MediaType.APPLICATION_JSON)
                .header("X-Correlation-Id", correlationId)
                .retrieve().body(User.class);
    }
}
