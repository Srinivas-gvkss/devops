package com.gvkss.patil.user_service.security;

import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Argon2 Password Encoder - Modern alternative to BCrypt
 * More tunable and often faster than BCrypt for equivalent security
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Component
public class Argon2PasswordEncoderConfig {
    
    /**
     * Create Argon2 password encoder with optimized settings
     * 
     * @return Argon2 password encoder
     */
    public PasswordEncoder createArgon2Encoder() {
        // Argon2 parameters matching existing password hashes in database
        // memory: 16384KB, iterations: 2, parallelism: 1
        // This matches the parameters used for existing password hashes
        return new Argon2PasswordEncoder(16, 32, 1, 16384, 2);
    }
}
