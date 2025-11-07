import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class ForcePasswordReencode {
    public static void main(String[] args) {
        // This is a utility to generate a properly encoded password hash
        // that matches the current system configuration
        
        String password = "Abcd@12345"; // The password you're trying to use
        PasswordEncoder encoder = new Argon2PasswordEncoder(16, 32, 1, 65536, 10);
        
        System.out.println("=== Password Re-encoding Utility ===");
        System.out.println("Password: " + password);
        
        String encodedPassword = encoder.encode(password);
        System.out.println("Encoded Password Hash:");
        System.out.println(encodedPassword);
        
        System.out.println("\n=== Verification Test ===");
        boolean matches = encoder.matches(password, encodedPassword);
        System.out.println("Verification result: " + matches);
        
        System.out.println("\n=== SQL Update Statement ===");
        System.out.println("UPDATE users SET password = '" + encodedPassword + "' WHERE email = 'support@gmail.com';");
        
        System.out.println("\n=== Instructions ===");
        System.out.println("1. Copy the SQL UPDATE statement above");
        System.out.println("2. Run it in your database");
        System.out.println("3. Try logging in again");
    }
}
