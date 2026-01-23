package com.taskgo.userservice.infrastructure.security.service;

import com.taskgo.userservice.domain.model.Email;
import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.port.repository.UserReadRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuthenticationService implements UserDetailsService {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationService.class);
    
    private final UserReadRepository userReadRepository;
    private final SecretKey jwtSigningKey;
    private final long jwtExpirationMs;
    
    public AuthenticationService(
            UserReadRepository userReadRepository,
            @Value("${app.security.jwt.secret}") String jwtSecret,
            @Value("${app.security.jwt.expiration:3600000}") long jwtExpirationMs) {
        if (jwtSecret == null || jwtSecret.trim().isEmpty()) {
            throw new IllegalArgumentException("JWT secret must be configured");
        }
        if (jwtSecret.length() < 32) {
            throw new IllegalArgumentException("JWT secret must be at least 32 characters long");
        }
        
        this.userReadRepository = userReadRepository;
        this.jwtSigningKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        this.jwtExpirationMs = jwtExpirationMs;
    }
    
    public String generateToken(String username, List<String> roles) {
        Instant now = Instant.now();
        Instant expiryDate = now.plus(jwtExpirationMs, ChronoUnit.MILLIS);
        
        String rolesString = String.join(",", roles);
        
        return Jwts.builder()
            .subject(username)
            .claim("roles", rolesString)
            .issuedAt(Date.from(now))
            .expiration(Date.from(expiryDate))
            .signWith(jwtSigningKey)
            .compact();
    }
    
    public String generateToken(Authentication authentication) {
        Instant now = Instant.now();
        Instant expiryDate = now.plus(jwtExpirationMs, ChronoUnit.MILLIS);
        
        String roles = authentication.getAuthorities().stream()
            .map(grantedAuthority -> grantedAuthority.getAuthority())
            .collect(Collectors.joining(","));
        
        return Jwts.builder()
            .subject(authentication.getName())
            .claim("roles", roles)
            .issuedAt(Date.from(now))
            .expiration(Date.from(expiryDate))
            .signWith(jwtSigningKey)
            .compact();
    }
    
    public Claims extractClaims(String token) {
        return Jwts.parser()
            .verifyWith(jwtSigningKey)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }
    
    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }
    
    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            String username = extractUsername(token);
            return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
        } catch (io.jsonwebtoken.security.SecurityException e) {
            logger.error("Invalid JWT signature: {}", e.getMessage());
        } catch (io.jsonwebtoken.MalformedJwtException e) {
            logger.error("Invalid JWT token: {}", e.getMessage());
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            logger.error("JWT token is expired: {}", e.getMessage());
        } catch (io.jsonwebtoken.UnsupportedJwtException e) {
            logger.error("JWT token is unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            logger.error("JWT claims string is empty: {}", e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error during JWT validation: {}", e.getMessage());
        }
        return false;
    }
    
    private boolean isTokenExpired(String token) {
        return extractClaims(token).getExpiration().before(new Date());
    }
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userReadRepository.findByEmail(Email.of(username))
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        
        List<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getValue()))
                .collect(Collectors.toList());
        
        return org.springframework.security.core.userdetails.User.builder()
            .username(user.getEmail().getValue())
            .password(user.getPassword().getValue()) // Note: This should be the hashed password
            .authorities(authorities)
            .accountExpired(false)
            .accountLocked(user.getStatus().getValue().equals("SUSPENDED"))
            .credentialsExpired(false)
            .disabled(user.getStatus().getValue().equals("DELETED"))
            .build();
    }
}