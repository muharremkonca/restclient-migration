package com.example.client;

import org.junit.jupiter.api.Test;
import org.springframework.http.*;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class RestClientMigrationBridgeTest {
    @Test
    void restClientCreatedFromTemplateUsesTheTemplateRequestInfrastructure() {
        String base = "https://users.example.test";
        RestTemplate existingTemplate = new RestTemplate();

        // Bind first: MockRestServiceServer decorates the template's request factory.
        MockRestServiceServer server =
                MockRestServiceServer.bindTo(existingTemplate).build();

        // The RestClient reuses the existing template's request factory/converters.
        RestClient migratedClient = RestClient.create(existingTemplate);

        server.expect(requestTo(base + "/users/7"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "{\"id\":7,\"name\":\"Dorothy\",\"email\":\"dorothy@example.test\"}",
                        MediaType.APPLICATION_JSON));

        User user = migratedClient.get()
                .uri(base + "/users/{id}", 7)
                .retrieve()
                .body(User.class);

        assertEquals(new User(7L, "Dorothy", "dorothy@example.test"), user);
        server.verify();
    }
}
