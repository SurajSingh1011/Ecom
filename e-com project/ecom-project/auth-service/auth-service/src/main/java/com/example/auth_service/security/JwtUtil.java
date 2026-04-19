package com.example.auth_service.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.security.PrivateKey;
import java.util.Date;
import java.util.Map;

public class JwtUtil {

    private static final PrivateKey PRIVATE_KEY = RsaKeyLoader.loadPrivateKey();

    public static String generateToken(String userId, String email, String role) {

        return Jwts.builder()
                .setSubject(userId)
                .claim("email", email)
                .claim("roles", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 15 * 60 * 1000))
                .signWith(PRIVATE_KEY, SignatureAlgorithm.RS256)
                .compact();
    }
}

