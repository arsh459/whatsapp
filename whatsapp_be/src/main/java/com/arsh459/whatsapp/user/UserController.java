package com.arsh459.whatsapp.user;

import com.arsh459.whatsapp.common.ApiException;
import com.arsh459.whatsapp.security.CurrentUserId;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<UserResponse> search(
            @RequestParam(defaultValue = "") String search,
            @CurrentUserId UUID currentUserId) {
        if (search.isBlank()) {
            throw ApiException.badRequest("Oops ... something went wrong");
        }
        return userService.search(search.trim(), currentUserId);
    }
}
