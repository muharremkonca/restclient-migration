package com.example.client;

import org.junit.jupiter.api.*;
import org.springframework.http.*;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.*;
import org.springframework.web.client.RestTemplate;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class RestTemplateUserClientTest {
    private static final String BASE = "https://users.example.test";
    private MockRestServiceServer server;
    private RestTemplateUserClient client;

    @BeforeEach void setUp() {
        RestTemplate template = new RestTemplate();
        server = MockRestServiceServer.bindTo(template).build();
        client = new RestTemplateUserClient(template, BASE);
    }

    @Test void getMapsJson() {
        server.expect(requestTo(BASE + "/users/1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(json(1, "Ada"), MediaType.APPLICATION_JSON));
        assertEquals(new User(1L, "Ada", "ada@example.test"), client.getUser(1));
        server.verify();
    }

    @Test void postSendsJsonBody() {
        server.expect(requestTo(BASE + "/users"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("{\"id\":null,\"name\":\"Grace\",\"email\":\"grace@example.test\"}"))
                .andRespond(withSuccess(json(2, "Grace"), MediaType.APPLICATION_JSON));
        User result = client.createUser(new User(null, "Grace", "grace@example.test"));
        assertEquals(2L, result.id());
        server.verify();
    }

    @Test void sendsCorrelationHeader() {
        server.expect(requestTo(BASE + "/users/3"))
                .andExpect(header("X-Correlation-Id", "trace-3"))
                .andRespond(withSuccess(json(3, "Katherine"), MediaType.APPLICATION_JSON));
        assertEquals("Katherine", client.getUserWithCorrelationId(3, "trace-3").name());
        server.verify();
    }

    @Test void exposes404AsHttpClientError() {
        server.expect(requestTo(BASE + "/users/404"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));
        assertThrows(HttpClientErrorException.NotFound.class, () -> client.getUser(404));
        server.verify();
    }

    private static String json(long id, String name) {
        return "{\"id\":" + id + ",\"name\":\"" + name + "\",\"email\":\"ada@example.test\"}";
    }
}
