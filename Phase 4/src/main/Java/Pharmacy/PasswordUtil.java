package Pharmacy; // Places this class in the pharmacy package.

import java.security.MessageDigest; // Compares password hashes safely.
import java.security.SecureRandom; // Generates unpredictable random salt.
import java.util.Base64; // Converts binary data into storable text.
import javax.crypto.SecretKeyFactory; // Performs password hashing.
import javax.crypto.spec.PBEKeySpec; // Defines the password and salt settings.

// Provides methods to hash passwords and verify login passwords.
public class PasswordUtil {

    private static final int ITERATIONS = 210000; // Repeats hashing to make guessing harder.
    private static final int KEY_LENGTH = 256; // Creates a 256-bit password hash.
    private static final int SALT_LENGTH = 16; // Uses a 16-byte random salt.

    public static String hashPassword(String password) throws Exception {
        byte[] salt = new byte[SALT_LENGTH]; // Creates space for the random salt.
        new SecureRandom().nextBytes(salt); // Fills the salt with random bytes.

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(), salt, ITERATIONS, KEY_LENGTH); // Sets hashing inputs.

        byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).getEncoded(); // Generates the password hash.

        spec.clearPassword(); // Clears the password from the specification object.

        // Stores the salt and hash together so they can be checked during login.
        return Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verifyPassword(String password, String storedValue)
            throws Exception {
        String[] parts = storedValue.split(":"); // Separates the salt and saved hash.

        if (parts.length != 2) { // Checks whether the stored value has the expected format.
            return false; // Rejects malformed stored values.
        }

        byte[] salt = Base64.getDecoder().decode(parts[0]); // Recovers the original salt.
        byte[] expectedHash = Base64.getDecoder().decode(parts[1]); // Recovers the saved hash.

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(), salt, ITERATIONS, KEY_LENGTH); // Uses the same settings.

        byte[] actualHash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).getEncoded(); // Hashes the password entered at login.

        spec.clearPassword(); // Clears the temporary password from the specification object.

        // Returns true only if the entered password matches the saved hash.
        return MessageDigest.isEqual(expectedHash, actualHash);
    }
}

