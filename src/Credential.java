// COURSE: Password validation with a custom checked exception and finally cleanup.
import java.io.Serializable;
import java.security.*;
import java.util.Arrays;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Stores a salted password verifier. Plaintext is used only while checking or creating it. */
public final class Credential implements Serializable {
    private static final long serialVersionUID = 1L;
    private final byte[] salt = new byte[16];
    private final byte[] verifier;

    public Credential(char[] password) throws InvalidPasswordException {
        if (password.length < 8) throw new InvalidPasswordException("Use at least eight characters.");
        new SecureRandom().nextBytes(salt);
        verifier = hash(password);
    }
    private byte[] hash(char[] value) {
        PBEKeySpec spec = new PBEKeySpec(value, salt, 210000, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (GeneralSecurityException e) { throw new IllegalStateException("Password hashing unavailable.", e); }
        finally { spec.clearPassword(); }
    }
    public boolean matches(char[] candidate) {
        byte[] calculated = hash(candidate);
        try { return MessageDigest.isEqual(calculated, verifier); }
        finally { Arrays.fill(calculated, (byte) 0); }
    }
}

