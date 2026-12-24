package io.centralweb.labs_service.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class TokenService {

    private static final String ISSUER = "auth-api";

    private final Algorithm algorithm;

    public TokenService(@Value("${TOKEN_SECRET}") String secret) {
        this.algorithm = Algorithm.HMAC512(secret);
    }

    public Optional<AuthenticatedUser> validateToken(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }

        try {
            DecodedJWT decodedJWT = JWT.require(algorithm)
                    .withIssuer(ISSUER)
                    .build()
                    .verify(token);

            String email = decodedJWT.getSubject();
            String idClaim = decodedJWT.getClaim("id").asString();
            String role = decodedJWT.getClaim("role").asString();

            if (email == null || email.isBlank()
                    || idClaim == null || idClaim.isBlank()
                    || role == null || role.isBlank()) {
                log.debug("Token JWT sem claims obrigatórios (subject, id ou role).");
                return Optional.empty();
            }

            UUID userId = UUID.fromString(idClaim);
            return Optional.of(new AuthenticatedUser(userId, email, role));
        } catch (JWTVerificationException | IllegalArgumentException e) {
            log.debug("Falha ao validar token JWT: {}", e.getMessage());
            return Optional.empty();
        }
    }
}
