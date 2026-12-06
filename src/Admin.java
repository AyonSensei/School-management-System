/** Admin profile and its role-specific data. */
public final class Admin extends Person {
    private static final long serialVersionUID = 1L;
    
    public Admin(String id, String name, Credential password) {
        super(id, name, password);
        
    }
    @Override public void displayInfo() { System.out.println(toString()); }
    @Override public String getRole() { return "Admin"; }
}
