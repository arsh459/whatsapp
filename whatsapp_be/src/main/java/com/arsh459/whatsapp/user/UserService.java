package com.arsh459.whatsapp.user;

import com.arsh459.whatsapp.common.ApiException;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    public User getUser(UUID id) {
        return users.findById(id).orElseThrow(() -> ApiException.badRequest("User does not exist"));
    }

    @Transactional
    public UserResponse changePicture(UUID id, String picture) {
        User user = getUser(id);
        user.setPicture(picture);
        return UserResponse.from(user);
    }

    public List<UserResponse> search(String keyword, UUID currentUserId) {
        String pattern = "%" + escapeLikeWildcards(keyword) + "%";
        return users.search(pattern, currentUserId).stream().map(UserResponse::from).toList();
    }

    private static String escapeLikeWildcards(String keyword) {
        return keyword.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
