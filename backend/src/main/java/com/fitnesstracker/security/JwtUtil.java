package com.fitnesstracker.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.function.Function;

@Component
public class JwtUtil {
    @Value("${jwt.secret}") private String secret;
    @Value("${jwt.expiration}") private Long expiration;

    private Key key() { return Keys.hmacShaKeyFor(secret.getBytes()); }

    public String extractUsername(String token) {
        return Jwts.parserBuilder().setSigningKey(key()).build().parseClaimsJws(token).getBody().getSubject();
    }

    public String generateToken(UserDetails u) {
        return Jwts.builder().setClaims(new HashMap<>()).setSubject(u.getUsername())
                .setIssuedAt(new Date()).setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key(), SignatureAlgorithm.HS256).compact();
    }

    public boolean validateToken(String token, UserDetails u) {
        try {
            String username = extractUsername(token);
            Date exp = Jwts.parserBuilder().setSigningKey(key()).build().parseClaimsJws(token).getBody().getExpiration();
            return username.equals(u.getUsername()) && exp.after(new Date());
        } catch (Exception e) { return false; }
    }
}
