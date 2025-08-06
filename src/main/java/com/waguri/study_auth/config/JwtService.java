package com.waguri.study_auth.config;

import java.security.Key;
import java.util.Date;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.waguri.study_auth.entity.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;



@Service
public class JwtService {

     @Value("${application.security.jwt.secret-key}")
     private  String secretKey;      

     @Value("${application.security.jwt.expiration}")
     private  long expiration;

     @Value("${application.security.jwt.refresh-token.expiration}")
     private  long refreshTokenExpiration;

     @Value("${application.security.jwt.reset-token.expiration}")
     private long resetPasswordExpiration;

     public String extractUsername(String token) {
         return extractClaim(token, Claims::getSubject);
     }

     public <T> T extractClaim(String token, Function<Claims, T> claimsResolver){
          return claimsResolver.apply(extractAllClaims(token));
     }

     //extract userId
     public Integer extractUserId(String token) {
          return extractClaim(token, claims -> Integer.parseInt(claims.get("userId").toString()));
     }

     //extract email
     public String extractEmail(String token) {
          return extractClaim(token, claims -> claims.get("email", String.class));
     }

     //extract role
     public String extractRole(String token) {
          return extractClaim(token, claims -> claims.get("role", String.class));
     }

     //extract expiration date
     public Date extractExpiration(String token) {
          return extractClaim(token, Claims::getExpiration);
     }


     public String generateToken(User user) {
          return buildToken(user, expiration);
     }

     public String generateRefreshToken(User user) {
          return buildToken(user, refreshTokenExpiration);
     }

     public String generateTimeToken(UserDetails userDetails) {
          return buildToken((User) userDetails, refreshTokenExpiration);
     }

     public String buildToken(User user, long exp) {
          List<String> authorities = user.getAuthorities()
                    .stream()
                    .map(authority -> authority.getAuthority())
                    .collect(Collectors.toList());
           
           return Jwts.builder()
                    .setSubject(user.getUsername())
                    .claim("userId", user.getId())
                    .claim("email", user.getEmail())
                    .claim("authorities",authorities)
                    .setIssuedAt(new Date(System.currentTimeMillis()))
                    .setExpiration(new Date(System.currentTimeMillis() + exp))
                    .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                    .compact();
     }

     private Claims extractAllClaims(String token) {
          return Jwts
          .parserBuilder()
          .setSigningKey(getSignInKey())
          .build()
          .parseClaimsJws(token)
          .getBody();
     }


     //validate token
     public boolean isTokenValid(String token, UserDetails user) {
          final String username = extractUsername(token);
          return (username.equals(user.getUsername()) && !isTokenExpired(token));
     }
     

     private boolean isTokenExpired(String token) {
          return extractExpiration(token).before(new Date());
     }

     //set key
     private Key getSignInKey() {
          byte[] keyBytes = Decoders.BASE64.decode(secretKey);
          return Keys.hmacShaKeyFor(keyBytes);
     }
}

