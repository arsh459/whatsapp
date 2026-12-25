package com.arsh459.whatsapp.user;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("""
            select u from User u
            where u.id <> :excludedId
              and (lower(u.name) like lower(:pattern) escape '\\'
                or lower(u.email) like lower(:pattern) escape '\\')
            order by u.name
            """)
    List<User> search(String pattern, UUID excludedId);
}
