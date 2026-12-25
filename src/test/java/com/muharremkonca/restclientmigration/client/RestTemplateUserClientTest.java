package com.muharremkonca.restclientmigration.client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

@SuppressWarnings("removal")
class RestTemplateUserClientTest {
    private static final String BASE_URL = "https://users.example.test";
    private MockRestServiceServer server;
    private RestTemplateUserClient client;

    @BeforeEach
    void setUp() {
        RestTemplate template = new RestTemplate();
        server = MockRestServiceServer.bindTo(template).build();
        client = new RestTemplateUserClient(template, BASE_URL);
    }

    @Test
    void getsUserAndMapsJson() {
        server.expect(requestTo(BASE_URL + "/users/1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(userJson(1, "Ada Lovelace"), MediaType.APPLICATION_JSON));
        assertEquals(new User(1L, "Ada Lovelace", "ada@example.test"), client.getUser(1));
        server.verify();
    }

    @Test
    void postsUserAsJson() {
        server.expect(requestTo(BASE_URL + "/users"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {"id":null,"name":"Grace Hopper","email":"grace@example.test"}
                        """))
                .andRespond(withSuccess(userJson(2, "Grace Hopper"), MediaType.APPLICATION_JSON));
        User created = client.createUser(new User(null, "Grace Hopper", "grace@example.test"));
        assertEquals(2L, created.id());
        assertEquals("Grace Hopper", created.name());
        server.verify();
    }

    @Test
    void sendsCorrelationIdHeader() {
        server.expect(requestTo(BASE_URL + "/users/3"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("X-Correlation-Id", "trace-123"))
                .andRespond(withSuccess(userJson(3, "Katherine Johnson"), MediaType.APPLICATION_JSON));
        assertEquals("Katherine Johnson",
                client.getUserWithCorrelationId(3, "trace-123").name());
        server.verify();
    }

    @Test
    void maps404ToNotFoundException() {
        server.expect(requestTo(BASE_URL + "/users/404"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));
        assertThrows(HttpClientErrorException.NotFound.class, () -> client.getUser(404));
        server.verify();
    }

    @Test
    void maps500ToServerErrorException() {
        server.expect(requestTo(BASE_URL + "/users/500"))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));
        assertThrows(HttpServerErrorException.InternalServerError.class, () -> client.getUser(500));
        server.verify();
    }

    private static String userJson(long id, String name) {
        return """
                {"id":%d,"name":"%s","email":"ada@example.test"}
                """.formatted(id, name);
    }
}
