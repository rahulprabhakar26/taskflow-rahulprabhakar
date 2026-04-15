package com.taskflow.security;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
@Service
public class JwtService {
    private final SecretKey signingKey;
    private final long expiration;
    public JwtService(@Value("${jwt.secret}") String secret, @Value("${jwt.expiration}") long expiration) {
        this.signingKey = buildKey(secret);
        this.expiration = expiration;
    }
    public String generateToken(UUID userId, String email) {
        Date now = new Date();
        return Jwts.builder().subject(userId.toString()).claim("email", email).issuedAt(now).expiration(new Date(now.getTime() + expiration)).signWith(signingKey).compact();
    }
    public Claims extractAllClaims(String token) {
        return Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
    }
    public boolean isTokenValid(String token) { try { return extractAllClaims(token).getExpiration().after(new Date()); } catch (Exception ex) { return false; } }
    private SecretKey buildKey(String secret) {
        try { return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret)); }
        catch (Exception ex) { return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); }
    }
}
