/** Teacher profile and its role-specific data. */
public final class Teacher extends SchoolMember implements Searchable {
    private static final long serialVersionUID = 1L;
    
    String contact;
    public Teacher(String id, String name) { super(id, name); }
    private void readObject(java.io.ObjectInputStream in) throws java.io.IOException, ClassNotFoundException {
        in.defaultReadObject();
        if (username() == null) setUsername(name());
    }
    @Override public boolean searchById(int number) { return id().equals("T" + number); }
    @Override public void displayInfo() { System.out.println(toString()); }
    @Override public String getRole() { return "Teacher"; }
}
