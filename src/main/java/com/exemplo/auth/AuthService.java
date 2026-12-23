package com.exemplo.auth;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class AuthService {
    public record Tokens(String accessToken, String refreshToken) {}

    private final UserRepository users;
    private final TokenRepository tokens;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final SecureRandom random = new SecureRandom();

    AuthService(UserRepository users, TokenRepository tokens, PasswordEncoder encoder, JwtService jwt) {
        this.users = users; this.tokens = tokens; this.encoder = encoder; this.jwt = jwt;
    }

    void register(String email, String password) {
        email = normalize(email);
        if (users.findByEmail(email).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        users.save(new User(email, encoder.encode(password)));
    }

    Tokens login(String email, String password) {
        User user = users.findByEmail(normalize(email))
            .filter(u -> encoder.matches(password, u.passwordHash))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas"));
        return issue(user);
    }

    // rotação: o refresh antigo morre e nasce um novo
    Tokens refresh(String raw) {
        return issue(consume(raw, Token.Type.REFRESH));
    }

    void logout(String raw) {
        tokens.findByHashAndType(sha256(raw), Token.Type.REFRESH).ifPresent(tokens::delete);
    }

    void forgotPassword(String email) {
        users.findByEmail(normalize(email)).ifPresent(user -> {
            String raw = create(user, Token.Type.RESET, Duration.ofMinutes(15));
            // SIMULAÇÃO de e-mail. Em produção, envie por e-mail e nunca logue o token.
            System.out.println("Token de recuperação de " + user.email + ": " + raw);
        });
    }

    void resetPassword(String raw, String newPassword) {
        User user = consume(raw, Token.Type.RESET);
        user.passwordHash = encoder.encode(newPassword);
        tokens.deleteAllOf(user); // derruba refresh tokens e outros resets
    }

    private Tokens issue(User user) {
        return new Tokens(jwt.create(user), create(user, Token.Type.REFRESH, Duration.ofDays(7)));
    }

    private String create(User user, Token.Type type, Duration ttl) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        tokens.save(new Token(sha256(raw), type, user, Instant.now().plus(ttl)));
        return raw;
    }

    private User consume(String raw, Token.Type type) {
        return tokens.findByHashAndType(sha256(raw), type)
            .filter(t -> t.expiresAt.isAfter(Instant.now()))
            .filter(t -> tokens.consume(t.id) == 1)
            .map(t -> t.user)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido ou expirado"));
    }

    private static String normalize(String email) { return email.trim().toLowerCase(Locale.ROOT); }

    private static String sha256(String value) {
        try {
            var digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
