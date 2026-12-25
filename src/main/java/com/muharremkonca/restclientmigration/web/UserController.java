package com.muharremkonca.restclientmigration.web;

import com.muharremkonca.restclientmigration.client.User;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/users")
public class UserController {
    private final AtomicLong sequence = new AtomicLong(2);
    private final Map<Long, User> users = new ConcurrentHashMap<>();

    public UserController() {
        users.put(1L, new User(1L, "Ada Lovelace", "ada@example.test"));
        users.put(2L, new User(2L, "Grace Hopper", "grace@example.test"));
    }

    @GetMapping("/{id}")
    public User getUser(@PathVariable long id) {
        User user = users.get(id);
        if (user == null) {
            throw new UserNotFoundException(id);
        }
        return user;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public User createUser(@RequestBody User request) {
        long id = sequence.incrementAndGet();
        User created = new User(id, request.name(), request.email());
        users.put(id, created);
        return created;
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    static class UserNotFoundException extends RuntimeException {
        UserNotFoundException(long id) {
            super("User not found: " + id);
        }
    }
}
