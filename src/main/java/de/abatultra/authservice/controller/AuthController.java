package de.abatultra.authservice.controller;

import de.abatultra.authservice.dto.UserInfoDTO;
import de.abatultra.authservice.exception.InvalidCredentialsException;
import de.abatultra.authservice.service.AuthService;
import de.abatultra.authservice.service.VerifiedIdentity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;

@RestController
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }






    @GetMapping("/me")
    public ResponseEntity<UserInfoDTO> getCurrentUser
            //required=false because without -> 400 (when required=true)
            (@RequestHeader(value = HttpHeaders.AUTHORIZATION,required = false) String authorization) {
        VerifiedIdentity identity = authService.verify(authorization)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid or missing token"));
        return ResponseEntity.ok(authService.getCurrentUser(UUID.fromString(identity.userId())));
    }

}
