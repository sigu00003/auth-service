package de.abatultra.authservice.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO (

        @NotBlank(message = "Username or email is required")
        String usernameOrEmail,
        @NotBlank(message = "Password is required")
        String password
) {
        @Override
        public String toString() {
                return "LoginRequestDTO[username/email=" + usernameOrEmail + ", password=***]";
        }
}