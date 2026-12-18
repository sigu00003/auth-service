package de.abatultra.authservice.controller;

import de.abatultra.authservice.dto.AuthResponseDTO;
import de.abatultra.authservice.dto.LoginRequestDTO;
import de.abatultra.authservice.dto.RegisterRequestDTO;
import de.abatultra.authservice.dto.UserInfoDTO;
import de.abatultra.authservice.exception.InvalidCredentialsException;
import de.abatultra.authservice.service.AuthService;
import de.abatultra.authservice.service.VerifiedIdentity;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name="Authentication")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserInfoDTO> register (@Valid @RequestBody RegisterRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerUser(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login (@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }



    @Hidden
    @RequestMapping("/verify")
    public ResponseEntity<Void> verify(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {

        Optional<VerifiedIdentity> result = authService.verify(authorization);

        if (result.isPresent()) {
            VerifiedIdentity id = result.get();
            return ResponseEntity.ok()
                    .header("X-Auth-User", id.userId())
                    .header("X-Auth-Role", id.role())
                    .build();
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }



    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/me")
    public ResponseEntity<UserInfoDTO> getCurrentUser
            //required=false because without -> 400 (when required=true)
            (@RequestHeader(value = HttpHeaders.AUTHORIZATION,required = false) String authorization) {
        VerifiedIdentity identity = authService.verify(authorization)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid or missing token"));
        return ResponseEntity.ok(authService.getCurrentUser(UUID.fromString(identity.userId())));
    }

}
