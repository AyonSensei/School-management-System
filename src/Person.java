// COURSE: Abstraction and encapsulation. One abstract superclass owns private profile state.
import java.io.Serializable;

/** Abstract parent for all three roles. IDs stay stable when names change. */
public abstract class Person implements Serializable, Named, Identified {
    private static final long serialVersionUID = 1L;
    private final String id;
    private String name;
    private Credential credential;
    protected void replaceCredential(Credential value) { credential = value; }

    protected Person(String id, String name, Credential credential) {
        this.id = id;
        rename(name);
        this.credential = credential;
    }
    public String id() { return id; }
    public String name() { return name; }
    public void rename(String value) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException("Enter a name.");
        name = value.trim();
    }
    public boolean accepts(char[] password) { return credential != null && credential.matches(password); }
    public abstract String getRole();
    public abstract void displayInfo();
    public final String role() { return getRole(); }
    @Override public String toString() { return id + " | " + name + " | " + role(); }
}

