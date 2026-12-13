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
        Set<Role> roles,
        Instant createdAt
) {

    public static UserInfoDTO from (User user) {
        return new UserInfoDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRoles(),
                user.getCreatedAt()
        );
    }

}
