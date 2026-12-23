package com.exemplo.auth;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
    public enum Role { USER, ADMIN }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(unique = true, nullable = false)
    String email;
    @Column(nullable = false)
    String passwordHash;
    @Enumerated(EnumType.STRING)
    Role role = Role.USER;

    protected User() {}
    User(String email, String passwordHash) { this.email = email; this.passwordHash = passwordHash; }
}
