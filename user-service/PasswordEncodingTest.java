import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordEncodingTest {
    public static void main(String[] args) {
        String testPassword = "Abcd@12345"; // The password from the image
        System.out.println("Testing password encoding for: " + testPassword);
        System.out.println("==========================================");
        
        // Test Argon2 (current system encoder)
        Argon2PasswordEncoder argon2Encoder = Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
        
        System.out.println("\n=== Argon2PasswordEncoder Test ===");
        long startTime = System.currentTimeMillis();
        String argon2Hash = argon2Encoder.encode(testPassword);
        long encodeTime = System.currentTimeMillis() - startTime;
        System.out.println("Encode time: " + encodeTime + "ms");
        System.out.println("Argon2 Hash: " + argon2Hash);
        
        // Test verification
        startTime = System.currentTimeMillis();
        boolean argon2Match = argon2Encoder.matches(testPassword, argon2Hash);
        long verifyTime = System.currentTimeMillis() - startTime;
        System.out.println("Verify time: " + verifyTime + "ms");
        System.out.println("Verification result: " + argon2Match);
        
        // Test BCrypt for comparison
        BCryptPasswordEncoder bcryptEncoder = new BCryptPasswordEncoder(9);
        
        System.out.println("\n=== BCryptPasswordEncoder Test ===");
        startTime = System.currentTimeMillis();
        String bcryptHash = bcryptEncoder.encode(testPassword);
        encodeTime = System.currentTimeMillis() - startTime;
        System.out.println("Encode time: " + encodeTime + "ms");
        System.out.println("BCrypt Hash: " + bcryptHash);
        
        // Test verification
        startTime = System.currentTimeMillis();
        boolean bcryptMatch = bcryptEncoder.matches(testPassword, bcryptHash);
        verifyTime = System.currentTimeMillis() - startTime;
        System.out.println("Verify time: " + verifyTime + "ms");
        System.out.println("Verification result: " + bcryptMatch);
        
        // Test cross-encoder verification (should fail)
        System.out.println("\n=== Cross-Encoder Test (Should Fail) ===");
        boolean crossMatch1 = argon2Encoder.matches(testPassword, bcryptHash);
        boolean crossMatch2 = bcryptEncoder.matches(testPassword, argon2Hash);
        System.out.println("Argon2 encoder with BCrypt hash: " + crossMatch1);
        System.out.println("BCrypt encoder with Argon2 hash: " + crossMatch2);
        
        System.out.println("\n==========================================");
        System.out.println("If cross-encoder tests return false, this confirms");
        System.out.println("the password encoder mismatch issue.");
    }
}
