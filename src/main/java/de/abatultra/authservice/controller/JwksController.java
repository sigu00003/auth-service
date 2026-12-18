package de.abatultra.authservice.controller;

import de.abatultra.authservice.config.JwtKeyProvider;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigInteger;
import java.security.interfaces.RSAPublicKey;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * Exposes the public signing key as a JWKS document.
 * Not used by the gateway (ForwardAuth verifies tokens via /verify),
 * Lets other services validate tokens locally without calling the auth service
 */

@Hidden
@RestController
public class JwksController {

    private final JwtKeyProvider keys;

    public JwksController(JwtKeyProvider keys) { this.keys = keys; }

    @GetMapping("/.well-known/jwks.json")
    public Map<String, Object> jwks() {
        RSAPublicKey key = keys.publicKey();
        return Map.of("keys", List.of(Map.of(
                "kty", "RSA", "use", "sig", "alg", "RS256",
                "kid", keys.keyId(),
                "n", encode(key.getModulus()),
                "e", encode(key.getPublicExponent()))));
    }

    private static String encode(BigInteger value) {
        byte[] bytes = value.toByteArray();
        if (bytes.length > 1 && bytes[0] == 0) {
            bytes = Arrays.copyOfRange(bytes, 1, bytes.length);
        }
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }


    // ====================================
    //        WENN NOCH ZEIT DA IST
    // ====================================

}
