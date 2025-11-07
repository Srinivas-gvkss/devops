import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordPerformanceTest {
    public static void main(String[] args) {
        String password = "TestPassword123!";
        
        // Test BCrypt strength 9
        BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder(9);
        long startTime = System.currentTimeMillis();
        String bcryptHash = bcrypt.encode(password);
        long bcryptEncodeTime = System.currentTimeMillis() - startTime;
        
        startTime = System.currentTimeMillis();
        boolean bcryptMatch = bcrypt.matches(password, bcryptHash);
        long bcryptVerifyTime = System.currentTimeMillis() - startTime;
        
        // Test Argon2
        Argon2PasswordEncoder argon2 = Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
        startTime = System.currentTimeMillis();
        String argon2Hash = argon2.encode(password);
        long argon2EncodeTime = System.currentTimeMillis() - startTime;
        
        startTime = System.currentTimeMillis();
        boolean argon2Match = argon2.matches(password, argon2Hash);
        long argon2VerifyTime = System.currentTimeMillis() - startTime;
        
        System.out.println("=== Password Performance Test ===");
        System.out.println("BCrypt Strength 9:");
        System.out.println("  Encode time: " + bcryptEncodeTime + "ms");
        System.out.println("  Verify time: " + bcryptVerifyTime + "ms");
        System.out.println("  Match result: " + bcryptMatch);
        
        System.out.println("\nArgon2:");
        System.out.println("  Encode time: " + argon2EncodeTime + "ms");
        System.out.println("  Verify time: " + argon2VerifyTime + "ms");
        System.out.println("  Match result: " + argon2Match);
        
        System.out.println("\nPerformance Improvement:");
        System.out.println("  Verify speedup: " + String.format("%.1fx", (double)bcryptVerifyTime / argon2VerifyTime));
    }
}
