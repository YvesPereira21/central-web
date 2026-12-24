package io.centralweb.labs_service.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TokenServiceTest {

    private static final String SECRET = "test-secret-key-for-hmac512-verification-123456";
    private static final String ISSUER = "auth-api";

    private TokenService tokenService;

    @BeforeEach
    void setUp() {
        tokenService = new TokenService(SECRET);
    }

    @Test
    void validateToken_withValidPersonToken_returnsAuthenticatedUser() {
        UUID userId = UUID.randomUUID();
        String email = "lucas.silva@centralweb.io";
        String token = JWT.create()
                .withIssuer(ISSUER)
                .withSubject(email)
                .withClaim("id", userId.toString())
                .withClaim("role", "PERSON")
                .withExpiresAt(Instant.now().plusSeconds(300))
                .sign(Algorithm.HMAC512(SECRET));

        Optional<AuthenticatedUser> result = tokenService.validateToken(token);

        assertTrue(result.isPresent());
        AuthenticatedUser user = result.get();
        assertEquals(userId, user.userId());
        assertEquals(userId, user.getUserId());
        assertEquals(email, user.email());
        assertEquals("PERSON", user.role());
        assertTrue(user.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_PERSON")));
    }

    @Test
    void validateToken_withValidAdminToken_returnsRoleAdminAuthority() {
        UUID userId = UUID.randomUUID();
        String token = JWT.create()
                .withIssuer(ISSUER)
                .withSubject("admin@centralweb.io")
                .withClaim("id", userId.toString())
                .withClaim("role", "ADMIN")
                .withExpiresAt(Instant.now().plusSeconds(300))
                .sign(Algorithm.HMAC512(SECRET));

        Optional<AuthenticatedUser> result = tokenService.validateToken(token);

        assertTrue(result.isPresent());
        assertTrue(result.get().getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN")));
    }

    @Test
    void validateToken_withExpiredToken_returnsEmpty() {
        String token = JWT.create()
                .withIssuer(ISSUER)
                .withSubject("lucas.silva@centralweb.io")
                .withClaim("id", UUID.randomUUID().toString())
                .withClaim("role", "PERSON")
                .withExpiresAt(Instant.now().minusSeconds(60))
                .sign(Algorithm.HMAC512(SECRET));

        assertTrue(tokenService.validateToken(token).isEmpty());
    }

    @Test
    void validateToken_withWrongSecret_returnsEmpty() {
        String token = JWT.create()
                .withIssuer(ISSUER)
                .withSubject("lucas.silva@centralweb.io")
                .withClaim("id", UUID.randomUUID().toString())
                .withClaim("role", "PERSON")
                .withExpiresAt(Instant.now().plusSeconds(300))
                .sign(Algorithm.HMAC512("different-secret-key"));

        assertTrue(tokenService.validateToken(token).isEmpty());
    }

    @Test
    void validateToken_withWrongIssuer_returnsEmpty() {
        String token = JWT.create()
                .withIssuer("other-api")
                .withSubject("lucas.silva@centralweb.io")
                .withClaim("id", UUID.randomUUID().toString())
                .withClaim("role", "PERSON")
                .withExpiresAt(Instant.now().plusSeconds(300))
                .sign(Algorithm.HMAC512(SECRET));

        assertTrue(tokenService.validateToken(token).isEmpty());
    }

    @Test
    void validateToken_withNullBlankOrMalformedToken_returnsEmpty() {
        assertTrue(tokenService.validateToken(null).isEmpty());
        assertTrue(tokenService.validateToken("").isEmpty());
        assertTrue(tokenService.validateToken("   ").isEmpty());
        assertTrue(tokenService.validateToken("not-a-jwt").isEmpty());
    }

    @Test
    void validateToken_withNonUuidIdClaim_returnsEmptyWithoutThrowing() {
        String token = JWT.create()
                .withIssuer(ISSUER)
                .withSubject("lucas.silva@centralweb.io")
                .withClaim("id", "invalid-uuid")
                .withClaim("role", "PERSON")
                .withExpiresAt(Instant.now().plusSeconds(300))
                .sign(Algorithm.HMAC512(SECRET));

        assertTrue(tokenService.validateToken(token).isEmpty());
    }

    @Test
    void validateToken_withMissingRoleClaim_returnsEmptyWithoutThrowing() {
        String token = JWT.create()
                .withIssuer(ISSUER)
                .withSubject("lucas.silva@centralweb.io")
                .withClaim("id", UUID.randomUUID().toString())
                .withExpiresAt(Instant.now().plusSeconds(300))
                .sign(Algorithm.HMAC512(SECRET));

        assertTrue(tokenService.validateToken(token).isEmpty());
    }
}
