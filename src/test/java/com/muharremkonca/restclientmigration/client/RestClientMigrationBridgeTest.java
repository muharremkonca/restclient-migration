package com.muharremkonca.restclientmigration.client;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@SuppressWarnings("removal")
class RestClientMigrationBridgeTest {
    @Test
    void createsRestClientFromExistingRestTemplate() {
        String baseUrl = "https://users.example.test";
        RestTemplate existingTemplate = new RestTemplate();

        existingTemplate.getInterceptors().add((request, body, execution) -> {
            request.getHeaders().add("X-Legacy-Interceptor", "preserved");
            return execution.execute(request, body);
        });

        // Bind first: the mock server decorates the template request factory.
        MockRestServiceServer server = MockRestServiceServer.bindTo(existingTemplate).build();

        RestClient migratedClient = RestClient.create(existingTemplate);

        server.expect(requestTo(baseUrl + "/users/7"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("X-Legacy-Interceptor", "preserved"))
                .andRespond(withSuccess("""
                        {"id":7,"name":"Dorothy Vaughan","email":"dorothy@example.test"}
                        """, MediaType.APPLICATION_JSON));

        User user = migratedClient.get()
                .uri(baseUrl + "/users/{id}", 7)
                .retrieve()
                .body(User.class);

        assertEquals(new User(7L, "Dorothy Vaughan", "dorothy@example.test"), user);
        server.verify();
    }
}
