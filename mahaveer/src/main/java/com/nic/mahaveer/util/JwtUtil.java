package com.nic.mahaveer.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.function.Function;

@Component
public class JwtUtil {

    private String SECRET_KEY = "mysecretkey12345";
    private long EXPIRATION_TIME = 1000 * 60 * 60 * 5;



    // Generate JWT Token

    public String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username)                                                     // kis user ke liye token
                .setIssuedAt(new Date(System.currentTimeMillis()))                        // kab issue hua
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))    // expiry
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)                           // secret + algo
                .compact();
    }



    // Extract Username from Token

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }


    // Extract Expiration Date

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }


    //Extract Claims using function

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }


    //Validate Token

    public boolean validateToken(String token, String username) {
        final String extractedUsername = extractUsername(token);
        return (extractedUsername.equals(username) && !isTokenExpired(token));
    }


    //Check Token Expired or Not

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }


    //Extract All Claims

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();
    }
}
