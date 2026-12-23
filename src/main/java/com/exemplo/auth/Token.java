package com.exemplo.auth;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "tokens")
public class Token {
    public enum Type { REFRESH, RESET }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(unique = true, nullable = false)
    String hash;
    @Enumerated(EnumType.STRING)
    Type type;
    @ManyToOne(optional = false)
    User user;
    Instant expiresAt;

    protected Token() {}
    Token(String hash, Type type, User user, Instant expiresAt) {
        this.hash = hash; this.type = type; this.user = user; this.expiresAt = expiresAt;
    }
}
