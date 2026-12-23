package com.exemplo.auth;

import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
public class UserController {
    private final UserRepository users;
    UserController(UserRepository users) { this.users = users; }

    @GetMapping("/me")
    Map<String, Object> me(Authentication a) {
        return Map.of("email", a.getName(), "roles", a.getAuthorities().toString());
    }

    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    List<String> list() { return users.findAll().stream().map(u -> u.email).toList(); }
}
