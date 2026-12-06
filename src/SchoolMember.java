/** Shared self-service login for enrolled students and registered teachers. */
public abstract class SchoolMember extends Person {
    private static final long serialVersionUID = 1L;
    private String username = "";

    protected SchoolMember(String id, String name) { super(id, name, null); }
    public String username() { return username; }
    void setUsername(String value) { username = value; }

    // Import account fields written before the shared superclass existed.
    protected void restoreAccount(String login, Credential verifier, long expiry) {
        username = login == null ? name() : login;
        activationVerifier = verifier;
        validUntil = expiry;
    }

    private Credential activationVerifier;
    private long validUntil;

    String issueCode() throws InvalidPasswordException {
        byte[] bytes = new byte[16];
        new java.security.SecureRandom().nextBytes(bytes);
        String code = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        activationVerifier = new Credential(code.toCharArray());
        validUntil = System.currentTimeMillis() + java.time.Duration.ofHours(24).toMillis();
        return code;
    }
    boolean acceptsCode(String code) {
        return activationVerifier != null && System.currentTimeMillis() < validUntil
            && activationVerifier.matches(code.toCharArray());
    }
    void completeActivation(Credential password) {
        replaceCredential(password);
        activationVerifier = null;
        validUntil = 0;
    }

}
