package de.abatultra.authservice.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * Provides RSA keys for signing and verifying JWT tokens.
 * Keys can be loaded from PEM files or generated as ephemeral keys.
 */

@Slf4j
@Component
public class JwtKeyProvider {

    private final RSAPrivateKey privateKey;
    private final RSAPublicKey publicKey;
    private final String keyId;

    public JwtKeyProvider(
            @Value("${auth.jwt.private-key-path:}") String privateKeyPath,
            @Value("${auth.jwt.public-key-path:}") String publicKeyPath,
            @Value("${auth.jwt.ephemeral-keys:false}") boolean ephemeral) {
        try {
            // Load keys from PEM files if paths are provided, otherwise generate ephemeral keys if configured.
            if (!privateKeyPath.isBlank() && !publicKeyPath.isBlank()) {
                KeyFactory factory = KeyFactory.getInstance("RSA");

                this.privateKey = (RSAPrivateKey) factory.generatePrivate(
                        new PKCS8EncodedKeySpec(readPem(privateKeyPath)));

                this.publicKey = (RSAPublicKey) factory.generatePublic(
                        new X509EncodedKeySpec(readPem(publicKeyPath)));
            }

            // Generate ephemeral keys if configured, otherwise throw an exception.
            else if (ephemeral) {
                log.warn("Ephemeral JWT keys in use: tokens become invalid on restart. Never use in production.");

                KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
                generator.initialize(2048);
                KeyPair pair = generator.generateKeyPair();

                this.privateKey = (RSAPrivateKey) pair.getPrivate();
                this.publicKey = (RSAPublicKey) pair.getPublic();

            }

            else {
                throw new IllegalStateException(
                        "No JWT keys configured: set auth.jwt.private-key-path and auth.jwt.public-key-path");
            }

            if (publicKey.getModulus().bitLength() < 2048) {
                throw new IllegalStateException("RSA key must be at least 2048 bits");
            }


            this.keyId = computeKeyId(publicKey);


        } catch (GeneralSecurityException | java.io.IOException e) {
            throw new IllegalStateException("JWT keys could not be loaded", e);
        }
    }

    public RSAPrivateKey privateKey() { return privateKey; }
    public RSAPublicKey publicKey() { return publicKey; }
    public String keyId() { return keyId; }




    // Helper method to read a PEM file and return the decoded bytes, stripping the header/footer and whitespace.

    // Read a PEM file and return the decoded bytes, stripping the header/footer and whitespace.
    private static byte[] readPem(String path) throws java.io.IOException {
        String pem = Files.readString(Path.of(path))
                .replaceAll("-----BEGIN [A-Z ]+-----", "")
                .replaceAll("-----END [A-Z ]+-----", "")
                .replaceAll("\\s", "");
        return Base64.getDecoder().decode(pem); // decode the key from Base64
    }

    private static String computeKeyId(RSAPublicKey key) throws NoSuchAlgorithmException {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(key.getEncoded());
        return Base64.getUrlEncoder().withoutPadding().encodeToString(digest).substring(0, 16);
    }
}