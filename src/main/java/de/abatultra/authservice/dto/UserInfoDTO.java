package de.abatultra.authservice.dto;

import de.abatultra.authservice.model.Role;
import de.abatultra.authservice.model.User;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record UserInfoDTO(
        UUID id,
        String username,
        String email,
        Role role,
        Instant createdAt
) {

    public static UserInfoDTO from (User user) {
        return new UserInfoDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }

}
