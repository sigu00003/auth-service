package de.abatultra.authservice.service;

import de.abatultra.authservice.dto.AuthResponseDTO;
import de.abatultra.authservice.dto.LoginRequestDTO;
import de.abatultra.authservice.dto.RegisterRequestDTO;
import de.abatultra.authservice.dto.UserInfoDTO;
import de.abatultra.authservice.exception.InvalidCredentialsException;
import de.abatultra.authservice.model.User;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class AuthService {

    private final UserService userService;
    private final JwtService jwtService;

    public AuthService(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserInfoDTO registerUser (RegisterRequestDTO registerRequestDTO) {
        return userService.createUser(registerRequestDTO.username().trim(),
                registerRequestDTO.email().trim().toLowerCase(), registerRequestDTO.password());

    }

    @Transactional(readOnly = true)
    public AuthResponseDTO login (LoginRequestDTO loginRequestDTO) {
        String identifier = loginRequestDTO.usernameOrEmail().trim();
        Optional<User> user = identifier.contains("@") ?
                userService.findUserByEmail(identifier) :
                userService.findUserByUsername(identifier);
        boolean matchesPassword = userService.matchesPassword(user.orElse(null), loginRequestDTO.password());


        if (user.isEmpty() || !matchesPassword) {
            log.warn("Failed login attempt");
            throw new InvalidCredentialsException("Invalid credentials");
        }
        String token = jwtService.generateToken(user.get());

        return AuthResponseDTO.bearer(token, jwtService.getExpirationSeconds(), UserInfoDTO.from(user.get()));
    }

    public Optional<VerifiedIdentity> verify (String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return Optional.empty();
        }
        try {
            Claims claims = jwtService.parse(authorizationHeader.substring(7).trim());
            return Optional.of(new VerifiedIdentity(
                    claims.getSubject(),
                    claims.get("username", String.class),
                    claims.get("role", String.class)));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }


    @Transactional(readOnly = true)
    public UserInfoDTO getCurrentUser (UUID id) {
        User user = userService.findUserById(id)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));
        return UserInfoDTO.from(user);
    }


}
