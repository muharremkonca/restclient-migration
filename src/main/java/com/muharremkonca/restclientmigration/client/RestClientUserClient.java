package com.muharremkonca.restclientmigration.client;

import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

public class RestClientUserClient {
    private final RestClient restClient;

    public RestClientUserClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public User getUser(long id) {
        return restClient.get().uri("/users/{id}", id)
                .retrieve().body(User.class);
    }

    public User createUser(User user) {
        return restClient.post().uri("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .body(user).retrieve().body(User.class);
    }

    public User getUserWithCorrelationId(long id, String correlationId) {
        return restClient.get().uri("/users/{id}", id)
                .accept(MediaType.APPLICATION_JSON)
                .header("X-Correlation-Id", correlationId)
                .retrieve().body(User.class);
    }
}
