package com.exemplo.auth;

import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminSeed {
    @Bean
    CommandLineRunner seed(UserRepository users, PasswordEncoder encoder,
            @Value("${admin.email}") String email, @Value("${admin.password}") String password) {
        return args -> {
            String e = email.trim().toLowerCase(Locale.ROOT);
            if (e.isEmpty() || password.length() < 8 || users.findByEmail(e).isPresent()) return;
            User admin = new User(e, encoder.encode(password));
            admin.role = User.Role.ADMIN;
            users.save(admin);
        };
    }
}
