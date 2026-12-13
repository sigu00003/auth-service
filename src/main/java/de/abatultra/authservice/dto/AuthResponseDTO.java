package de.abatultra.authservice.dto;

public record AuthResponseDTO(
        String accessToken,
        String tokenType,
        long expiresIn,
        UserInfoDTO user
) {
    public static AuthResponseDTO bearer(String accessToken, long expiresInSeconds, UserInfoDTO user) {
        return new AuthResponseDTO(accessToken, "Bearer", expiresInSeconds, user);
    }
}
