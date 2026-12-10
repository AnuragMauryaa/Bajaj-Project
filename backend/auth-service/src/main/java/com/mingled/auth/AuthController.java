package com.mingled.auth;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final String REFRESH_COOKIE = "mingled_refresh";
    private final AuthService auth;
    private final boolean secureCookie;
    private final long refreshDays;

    public AuthController(AuthService auth,
            @Value("${mingled.auth.cookie-secure:false}") boolean secureCookie,
            @Value("${mingled.jwt.refresh-token-days}") long refreshDays) {
        this.auth = auth;
        this.secureCookie = secureCookie;
        this.refreshDays = refreshDays;
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse signUp(@Valid @RequestBody SignUpRequest request, HttpServletResponse response) {
        return deliver(auth.signUp(request.email(), request.password(), request.displayName()), response);
    }

    @PostMapping("/signin")
    public AuthResponse signIn(@Valid @RequestBody SignInRequest request, HttpServletResponse response) {
        return deliver(auth.signIn(request.email(), request.password()), response);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken,
            HttpServletResponse response) {
        if (refreshToken == null || refreshToken.isBlank()) throw new BadCredentialsException("Invalid refresh token");
        return deliver(auth.refresh(refreshToken), response);
    }

    @PostMapping("/signout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void signOut(@CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken,
            HttpServletResponse response) {
        auth.signOut(refreshToken);
        response.addHeader(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO).toString());
    }

    private AuthResponse deliver(AuthService.TokenResponse result, HttpServletResponse response) {
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        response.setHeader(HttpHeaders.PRAGMA, "no-cache");
        response.addHeader(HttpHeaders.SET_COOKIE,
                cookie(result.refreshToken(), Duration.ofDays(refreshDays)).toString());
        return new AuthResponse(result.tokenType(), result.accessToken(), result.expiresIn(), result.account());
    }

    private ResponseCookie cookie(String value, Duration maxAge) {
        return ResponseCookie.from(REFRESH_COOKIE, value)
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite("Strict")
                .path("/api/auth")
                .maxAge(maxAge)
                .build();
    }

    public record AuthResponse(String tokenType, String accessToken, long expiresIn,
            AuthService.AccountView account) { }
    public record SignUpRequest(@NotBlank @Email @Size(max = 320) String email,
            @NotBlank @Size(min = 12, max = 72) String password,
            @NotBlank @Size(min = 2, max = 80) String displayName) { }
    public record SignInRequest(@NotBlank @Email @Size(max = 320) String email,
            @NotBlank @Size(max = 72) String password) { }
}

