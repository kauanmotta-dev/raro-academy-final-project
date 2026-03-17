package br.com.raroacademy.rarohardwares.config.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.util.Date;

public class JwtUtil {
    private static final String DEFAULT_SECRET_KEY = "change-this-secret-key-change-this-secret-key";
    private static final String SECRET_KEY = resolveSecretKey();
    private static final long EXPIRATION = 1000 * 60 * 60 * 24; // 24h

    private static String resolveSecretKey() {
        String systemPropertySecret = System.getProperty("security.jwt.secret");
        if (systemPropertySecret != null && !systemPropertySecret.isBlank()) {
            return systemPropertySecret;
        }

        String environmentSecret = System.getenv("JWT_SECRET");
        if (environmentSecret != null && !environmentSecret.isBlank()) {
            return environmentSecret;
        }

        return DEFAULT_SECRET_KEY;
    }

    public static String generateToken(String email) {
        return Jwts.builder()
            .setSubject(email)
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
            .signWith(Keys.hmacShaKeyFor(SECRET_KEY.getBytes()), SignatureAlgorithm.HS256)
            .compact();
    }

    public static String extractEmail(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(Keys.hmacShaKeyFor(SECRET_KEY.getBytes()))
            .build()
            .parseClaimsJws(token)
            .getBody()
            .getSubject();
    }

    public static boolean isValid(String token) {
        try {
            extractEmail(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
