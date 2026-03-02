package com.anmolnar.fhirtest.controller;

import com.anmolnar.fhirtest.dto.AuthRequest;
import com.anmolnar.fhirtest.dto.AuthResponse;
import com.anmolnar.fhirtest.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final JwtTokenProvider tokenProvider;

    public AuthController(JwtTokenProvider tokenProvider) {
        this.tokenProvider = tokenProvider;
    }

    @PostMapping("/token")
    public ResponseEntity<?> generateToken(@RequestBody AuthRequest request) {
        logger.info("POST /api/auth/token - Generate JWT Token Request for user: {}", request.getUsername());

        // For demo purposes, we accept any username/password combination
        // In production, validate against a user database
        if (request.getUsername() == null || request.getUsername().isEmpty()) {
            logger.warn("Token request failed: Username is required");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new AuthResponse(null, "Username is required"));
        }

        // Validate role
        String role = request.getRole();
        if (role == null || (!role.equals("READ") && !role.equals("WRITE"))) {
            logger.warn("Token request failed: Invalid role '{}' for user {}", role, request.getUsername());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new AuthResponse(null, "Role must be READ or WRITE"));
        }

        String token = tokenProvider.generateToken(request.getUsername(), role);
        logger.info("JWT Token generated successfully for user: {} with role: {}", request.getUsername(), role);
        return ResponseEntity.ok(new AuthResponse(token, "Token generated successfully"));
    }

    @PostMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String bearerToken) {
        logger.info("POST /api/auth/validate - Validate JWT Token");

        if (bearerToken == null || !bearerToken.startsWith("Bearer ")) {
            logger.warn("Token validation failed: Invalid token format");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new AuthResponse(null, "Invalid token format"));
        }

        String token = bearerToken.substring(7);

        if (tokenProvider.validateToken(token) && !tokenProvider.isTokenExpired(token)) {
            String username = tokenProvider.extractUsername(token);
            String role = tokenProvider.extractRole(token);
            logger.info("Token validated successfully: User: {}, Role: {}", username, role);
            return ResponseEntity.ok(new AuthResponse(token, "Token is valid. User: " + username + ", Role: " + role));
        }

        logger.warn("Token validation failed: Invalid or expired token");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new AuthResponse(null, "Invalid or expired token"));
    }
}

