package org.example.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.entity.User;
import org.example.exception.UnauthorizedException;
import org.example.repository.UserRepository;
import org.example.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class JwtService {

    private final UserRepository userRepository;
    private final Environment environment;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.issuer:edu-platform}")
    private String issuer;

    @Value("${jwt.access-expiration-ms:900000}")
    private long accessTokenExpirationMs;

    @Value("${jwt.refresh-expiration-ms:1209600000}")
    private long refreshTokenExpirationMs;

    @Value("${jwt.allowed-clock-skew-seconds:60}")
    private long allowedClockSkewSeconds;

    private SecretKey signingKey;
    private final Set<String> revokedRefreshJti = ConcurrentHashMap.newKeySet();

    @PostConstruct
    public void init() {
        if (jwtSecret == null || jwtSecret.trim().isEmpty()) {
            throw new IllegalStateException("JWT secret is missing or empty");
        }
        byte[] keyBytes;
        try {
            keyBytes = Decoders.BASE64.decode(jwtSecret);
            if (keyBytes.length < 32) {
                throw new IllegalStateException("JWT secret must be at least 256 bits");
            }
        } catch (IllegalArgumentException e) {
            if (environment.getActiveProfiles().length > 0 && environment.getActiveProfiles()[0].contains("dev")) {
                log.warn("Invalid JWT secret '{}'. Using temporary key for development.", jwtSecret);
                keyBytes = generateTemporaryKey();
            } else {
                throw new IllegalStateException("Invalid Base64 JWT secret", e);
            }
        }
        signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    private byte[] generateTemporaryKey() {
        byte[] key = new byte[32];
        new SecureRandom().nextBytes(key);
        String tempSecret = Base64.getEncoder().encodeToString(key);
        log.info("Generated temporary JWT secret: {}", tempSecret);
        return key;
    }

    public Map<String, String> issueTokenPair(User user) {
        String accessToken = issueAccessToken(user);
        String refreshToken = issueRefreshToken(user);
        return Map.of(
                "accessToken", accessToken,
                "refreshToken", refreshToken,
                "tokenType", "Bearer",
                "expiresIn", String.valueOf(accessTokenExpirationMs / 1000)
        );
    }

    public String issueAccessToken(User user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .issuer(issuer)
                .subject(String.valueOf(user.getId()))
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(accessTokenExpirationMs)))
                .claim("phone", user.getPhoneNumber())
                .claim("roles", user.getRoles().stream().map(Enum::name).collect(Collectors.toList()))
                .signWith(signingKey)
                .compact();
    }

    public String issueRefreshToken(User user) {
        Instant now = Instant.now();
        String jti = UUID.randomUUID().toString();
        return Jwts.builder()
                .issuer(issuer)
                .subject(String.valueOf(user.getId()))
                .id(jti)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(refreshTokenExpirationMs)))
                .claim("type", "refresh")
                .signWith(signingKey)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(signingKey)
                    .requireIssuer(issuer)
                    .clockSkewSeconds(allowedClockSkewSeconds)
                    .build()
                    .parseSignedClaims(stripBearer(token));
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("JWT validation failed: {}", e.getMessage());
            return false;
        }
    }

    public Long getUserIdFromToken(String token) {
        if (!validateToken(token)) {
            throw new UnauthorizedException("The provided token is invalid or has expired", "INVALID_TOKEN");
        }
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(stripBearer(token))
                .getPayload();
        return Long.parseLong(claims.getSubject());
    }

    public String getPhoneFromToken(String token) {
        if (!validateToken(token)) {
            throw new UnauthorizedException("The provided token is invalid or has expired", "INVALID_TOKEN");
        }
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(stripBearer(token))
                .getPayload();
        return (String) claims.get("phone");
    }

    public boolean isRefreshToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .requireIssuer(issuer)
                    .build()
                    .parseSignedClaims(stripBearer(token))
                    .getPayload();
            return "refresh".equals(claims.get("type"));
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public User parseRefreshToken(String token) {
        if (!validateToken(token)) {
            throw new UnauthorizedException("The provided refresh token is invalid or has expired", "INVALID_REFRESH_TOKEN");
        }
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(stripBearer(token))
                .getPayload();
        if (!"refresh".equals(claims.get("type"))) {
            throw new UnauthorizedException("The provided token is not a valid refresh token", "INVALID_TOKEN_TYPE");
        }
        String jti = claims.getId();
        if (jti == null || revokedRefreshJti.contains(jti)) {
            throw new UnauthorizedException("The refresh token has been revoked", "REVOKED_TOKEN");
        }
        Long id = Long.parseLong(claims.getSubject());
        return userRepository.findById(id)
                .orElseThrow(() -> new UnauthorizedException("No user found for the provided refresh token", "USER_NOT_FOUND"));
    }

    public void revokeRefresh(String token) {
        if (!validateToken(token) || !isRefreshToken(token)) {
            throw new UnauthorizedException("The provided refresh token is invalid", "INVALID_REFRESH_TOKEN");
        }
        String jti = Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(stripBearer(token))
                .getPayload()
                .getId();
        revokedRefreshJti.add(jti);
    }

    public boolean isRefreshTokenRevokedByJti(String jti) {
        return revokedRefreshJti.contains(jti);
    }

    private String stripBearer(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new UnauthorizedException("Authentication token is required", "MISSING_TOKEN");
        }
        String trimmed = token.trim();
        return trimmed.toLowerCase().startsWith("bearer ") ? trimmed.substring(7) : trimmed;
    }

    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof UserPrincipal principal)) {
            return null;
        }
        Long userId = principal.getId();
        return userRepository.findById(userId).orElse(null);
    }
}