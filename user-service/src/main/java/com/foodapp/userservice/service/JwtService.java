package com.foodapp.userservice.service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.foodapp.userservice.entity.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;


//service
@Service
public class JwtService {
 private final SecretKey key;

 public JwtService(@Value("${jwt.secret}") String secret) {
     this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
 }

 public String createToken(User user) {
     return Jwts.builder()
             .subject(user.getId().toString())
             .claim("role", user.getRole().name())
             .issuedAt(new Date())
             .expiration(Date.from(Instant.now().plus(1, ChronoUnit.HOURS)))
             .signWith(key)
             .compact();
 }
 
 
 public Claims readToken(String token) {
	    return Jwts.parser().verifyWith(key).build()
	            .parseSignedClaims(token).getPayload();
	}
}