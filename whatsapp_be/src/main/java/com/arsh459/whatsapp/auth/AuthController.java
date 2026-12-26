package com.arsh459.whatsapp.auth;

import com.arsh459.whatsapp.common.ApiException;
import com.arsh459.whatsapp.common.MessageBody;
import com.arsh459.whatsapp.config.AppProperties;
import com.arsh459.whatsapp.security.TokenService;
import com.arsh459.whatsapp.user.User;
import com.arsh459.whatsapp.user.UserService;
import java.time.Duration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private static final String REFRESH_COOKIE = "refreshtoken";
    private static final String REFRESH_PATH = "/api/v1/auth/refreshtoken";

    private final AuthService authService;
    private final UserService userService;
    private final TokenService tokenService;
    private final AppProperties properties;

    public AuthController(
            AuthService authService,
            UserService userService,
            TokenService tokenService,
            AppProperties properties) {
        this.authService = authService;
        this.userService = userService;
        this.tokenService = tokenService;
        this.properties = properties;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        return startSession("register success.", authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return startSession("Login success.", authService.login(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<MessageBody> logout() {
        return withRefreshCookie("", Duration.ZERO).body(new MessageBody("logged out !"));
    }

    @PostMapping("/refreshtoken")
    public AuthResponse refreshToken(@CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) {
        if (refreshToken == null || refreshToken.isEmpty()) {
            throw notLoggedIn();
        }
        User user = tokenService.verifyRefreshToken(refreshToken)
                .map(userService::getUser)
                .orElseThrow(AuthController::notLoggedIn);
        return AuthResponse.of("Access token refreshed", user, tokenService.createAccessToken(user.getId()));
    }

    @GetMapping("/testingAuthMiddleware")
    public MessageBody testingAuthMiddleware() {
        return new MessageBody("hello");
    }

    private ResponseEntity<AuthResponse> startSession(String message, User user) {
        return withRefreshCookie(tokenService.createRefreshToken(user.getId()), properties.refreshTokenTtl())
                .body(AuthResponse.of(message, user, tokenService.createAccessToken(user.getId())));
    }

    private ResponseEntity.BodyBuilder withRefreshCookie(String value, Duration maxAge) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE, value)
                .httpOnly(true)
                .secure(properties.clientEndpoint().startsWith("https://"))
                .path(REFRESH_PATH)
                .maxAge(maxAge)
                .build();
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private static ApiException notLoggedIn() {
        return ApiException.unauthorized("you are not authorized please log in");
    }
}
