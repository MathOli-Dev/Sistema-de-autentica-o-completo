package com.exemplo.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    record Credentials(@NotBlank @Email String email, @NotBlank @Size(min = 8, max = 72) String password) {}
    record Refresh(@NotBlank String refreshToken) {}
    record Forgot(@NotBlank @Email String email) {}
    record Reset(@NotBlank String token, @NotBlank @Size(min = 8, max = 72) String newPassword) {}

    private final AuthService auth;
    AuthController(AuthService auth) { this.auth = auth; }

    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    void register(@Valid @RequestBody Credentials b) { auth.register(b.email(), b.password()); }

    @PostMapping("/login")
    AuthService.Tokens login(@Valid @RequestBody Credentials b) { return auth.login(b.email(), b.password()); }

    @PostMapping("/refresh")
    AuthService.Tokens refresh(@Valid @RequestBody Refresh b) { return auth.refresh(b.refreshToken()); }

    @PostMapping("/logout") @ResponseStatus(HttpStatus.NO_CONTENT)
    void logout(@Valid @RequestBody Refresh b) { auth.logout(b.refreshToken()); }

    @PostMapping("/forgot-password") @ResponseStatus(HttpStatus.ACCEPTED)
    void forgot(@Valid @RequestBody Forgot b) { auth.forgotPassword(b.email()); }

    @PostMapping("/reset-password") @ResponseStatus(HttpStatus.NO_CONTENT)
    void reset(@Valid @RequestBody Reset b) { auth.resetPassword(b.token(), b.newPassword()); }
}
