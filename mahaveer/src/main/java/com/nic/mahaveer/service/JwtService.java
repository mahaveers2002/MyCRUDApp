package com.nic.mahaveer.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    private final String SECRET_KEY = "mysecretkey";


    // Extract username (subject) from token
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }


    // Extract expiration date
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }


    // Generic claim extractor (Open the token, look inside, and return the specific detail you asked for.)
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }


    // Parse all claims
    private Claims extractAllClaims(String token) {
        return Jwts.parser()                                           // parses the token
                .setSigningKey(SECRET_KEY)                             // signing with secret key
                .parseClaimsJws(token)                                 // parses and validates sign
                .getBody();
    }


    // Check if token expired
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }


    // Generate token for UserDetails
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, userDetails.getUsername());
    }


    // Create token with claims and subject
    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims)                                                               // extra info
                .setSubject(subject)                                                             // username
                .setIssuedAt(new Date(System.currentTimeMillis()))                               // token creation time
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10))       // 10 hours
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)                                  // sign with secret
                .compact();                                                                      // build final string
    }


    // Updated: Validate with UserDetails directly
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }
}
