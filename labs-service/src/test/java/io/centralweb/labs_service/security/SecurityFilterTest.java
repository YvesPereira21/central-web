package io.centralweb.labs_service.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class SecurityFilterTest {

    private static final String SECRET = "test-secret-key-for-hmac512-verification-123456";

    private SecurityFilter securityFilter;
    private FilterChain filterChain;

    @BeforeEach
    void setUp() {
        securityFilter = new SecurityFilter(new TokenService(SECRET));
        filterChain = mock(FilterChain.class);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilterInternal_withValidCookieToken_setsAuthentication() throws Exception {
        UUID userId = UUID.randomUUID();
        String token = createValidToken(userId, "user@centralweb.io", "PERSON");

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie(SecurityFilter.ACCESS_TOKEN_COOKIE_NAME, token));
        MockHttpServletResponse response = new MockHttpServletResponse();

        securityFilter.doFilterInternal(request, response, filterChain);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        AuthenticatedUser principal = (AuthenticatedUser) auth.getPrincipal();
        assertEquals(userId, principal.getUserId());
        assertEquals("user@centralweb.io", principal.email());
        assertTrue(auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_PERSON")));
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_withValidBearerHeader_setsAuthentication() throws Exception {
        UUID userId = UUID.randomUUID();
        String token = createValidToken(userId, "admin@centralweb.io", "ADMIN");

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();

        securityFilter.doFilterInternal(request, response, filterChain);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        AuthenticatedUser principal = (AuthenticatedUser) auth.getPrincipal();
        assertEquals(userId, principal.getUserId());
        assertTrue(auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN")));
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_withMissingToken_leavesContextUnauthenticated() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        securityFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_withInvalidToken_leavesContextUnauthenticated() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie(SecurityFilter.ACCESS_TOKEN_COOKIE_NAME, "invalid.jwt.token"));
        MockHttpServletResponse response = new MockHttpServletResponse();

        securityFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    private String createValidToken(UUID userId, String email, String role) {
        return JWT.create()
                .withIssuer("auth-api")
                .withSubject(email)
                .withClaim("id", userId.toString())
                .withClaim("role", role)
                .withExpiresAt(Instant.now().plusSeconds(300))
                .sign(Algorithm.HMAC512(SECRET));
    }
}
