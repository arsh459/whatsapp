package com.arsh459.whatsapp.auth;

import com.arsh459.whatsapp.common.ApiException;
import com.arsh459.whatsapp.common.Text;
import com.arsh459.whatsapp.config.AppProperties;
import com.arsh459.whatsapp.user.User;
import com.arsh459.whatsapp.user.UserRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@.]+(\\.[^\\s@.]+)*\\.[^\\s@.]{2,}$");
    private static final int MAX_EMAIL_LENGTH = 254;
    private static final int BCRYPT_MAX_BYTES = 72;

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties properties;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, AppProperties properties) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
    }

    public User register(RegisterRequest request) {
        if (Text.isEmpty(request.name()) || Text.isEmpty(request.email()) || Text.isEmpty(request.password())) {
            throw ApiException.badRequest("Please fill all fields");
        }
        if (request.name().length() < 2 || request.name().length() > 16) {
            throw ApiException.badRequest("Please make sure name is between 2 and 16 characters long");
        }
        if (request.status() != null && request.status().length() > 64) {
            throw ApiException.badRequest("make sure your status is less than 64 characters");
        }
        if (request.email().length() > MAX_EMAIL_LENGTH || !EMAIL.matcher(request.email()).matches()) {
            throw ApiException.badRequest("Please make sure to provide a valid email address");
        }
        String email = request.email().toLowerCase(Locale.ROOT);
        if (users.existsByEmail(email)) {
            throw emailTaken();
        }
        if (request.password().length() < 6
                || request.password().getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw ApiException.badRequest("Please make sure password is between 6 and 72 characters long");
        }

        User user = new User(
                request.name(),
                email,
                Text.isEmpty(request.picture()) ? properties.defaultPicture() : request.picture(),
                Text.isEmpty(request.status()) ? properties.defaultStatus() : request.status(),
                passwordEncoder.encode(request.password()));
        try {
            return users.saveAndFlush(user);
        } catch (DataIntegrityViolationException exception) {
            throw emailTaken();
        }
    }

    public User login(LoginRequest request) {
        if (Text.isEmpty(request.email()) || Text.isEmpty(request.password())) {
            throw invalidCredentials();
        }
        return users.findByEmail(request.email().toLowerCase(Locale.ROOT))
                .filter(user -> passwordEncoder.matches(request.password(), user.getPassword()))
                .orElseThrow(AuthService::invalidCredentials);
    }

    private static ApiException emailTaken() {
        return ApiException.conflict("Please try again with different email address, this email already exists");
    }

    private static ApiException invalidCredentials() {
        return ApiException.notFound("Invalid credentials.");
    }
}
