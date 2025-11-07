import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;

public class Argon2ParameterTest {
    public static void main(String[] args) {
        String password = "Abcd@12345";
        String existingHash = "$argon2id$v=19$m=16384,t=2,p=1$9BKxnUI+BBqd1Y0wDbtpPQ$VcP1V+xSXFTg/v3jdJgJA+pZPg9xwUEQwLCWQPeOHog";
        
        System.out.println("=== Argon2 Parameter Mismatch Test ===");
        System.out.println("Password: " + password);
        System.out.println("Existing hash: " + existingHash);
        System.out.println();
        
        // Test with defaultsForSpringSecurity_v5_8()
        Argon2PasswordEncoder defaultEncoder = Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
        System.out.println("=== Testing with defaultsForSpringSecurity_v5_8() ===");
        boolean defaultMatch = defaultEncoder.matches(password, existingHash);
        System.out.println("Verification result: " + defaultMatch);
        
        // Test with custom parameters that match the existing hash
        // From the hash: m=16384, t=2, p=1
        Argon2PasswordEncoder customEncoder = new Argon2PasswordEncoder(16, 32, 1, 16384, 2);
        System.out.println();
        System.out.println("=== Testing with custom parameters (m=16384, t=2, p=1) ===");
        boolean customMatch = customEncoder.matches(password, existingHash);
        System.out.println("Verification result: " + customMatch);
        
        // Generate a new hash with the current default encoder
        String newHash = defaultEncoder.encode(password);
        System.out.println();
        System.out.println("=== New hash with current encoder ===");
        System.out.println("New hash: " + newHash);
        
        // Test verification of new hash with current encoder
        boolean newHashMatch = defaultEncoder.matches(password, newHash);
        System.out.println("New hash verification: " + newHashMatch);
        
        System.out.println();
        System.out.println("=== Solution ===");
        if (!defaultMatch && customMatch) {
            System.out.println("ISSUE CONFIRMED: Parameter mismatch!");
            System.out.println("The existing hash was created with different Argon2 parameters.");
            System.out.println("SOLUTION: Update the password with the current encoder configuration.");
            System.out.println();
            System.out.println("SQL UPDATE statement:");
            System.out.println("UPDATE users SET password = '" + newHash + "' WHERE email = 'support@gmail.com';");
        } else {
            System.out.println("No parameter mismatch detected.");
        }
    }
}
