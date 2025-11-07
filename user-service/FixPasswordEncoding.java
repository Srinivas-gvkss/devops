import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;

public class FixPasswordEncoding {
    public static void main(String[] args) {
        String password = "Abcd@12345";
        
        // Use the same encoder configuration as the current system
        Argon2PasswordEncoder encoder = Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
        
        System.out.println("=== Password Re-encoding with Current Configuration ===");
        System.out.println("Password: " + password);
        
        String encodedPassword = encoder.encode(password);
        System.out.println("New encoded password hash:");
        System.out.println(encodedPassword);
        
        // Verify the new hash works
        boolean matches = encoder.matches(password, encodedPassword);
        System.out.println("Verification test: " + matches);
        
        System.out.println();
        System.out.println("=== SQL UPDATE Statement ===");
        System.out.println("UPDATE users SET password = '" + encodedPassword + "' WHERE email = 'support@gmail.com';");
        
        System.out.println();
        System.out.println("=== Instructions ===");
        System.out.println("1. Copy the SQL UPDATE statement above");
        System.out.println("2. Run it in your database");
        System.out.println("3. Try logging in with password: " + password);
        System.out.println("4. The login should now work correctly");
    }
}
