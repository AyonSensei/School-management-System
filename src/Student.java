public final class Student extends SchoolMember implements Searchable {
    private static final long serialVersionUID = 1L;
    private String classId;
    public String classId() { return classId; }

    private void readObject(java.io.ObjectInputStream in) throws java.io.IOException, ClassNotFoundException {
        var fields = in.readFields();
        classId = (String) fields.get("classId", null);
        if (username() == null) {
            var schema = fields.getObjectStreamClass();
            String login = schema.getField("username") == null ? name() : (String) fields.get("username", null);
            Credential verifier = schema.getField("activationVerifier") == null ? null : (Credential) fields.get("activationVerifier", null);
            long expiry = schema.getField("validUntil") == null ? 0L : fields.get("validUntil", 0L);
            restoreAccount(login, verifier, expiry);
        }
    }
    public Student(String id, String name, String classId) {
        super(id, name);
        this.classId = classId;
    }
    @Override public boolean searchById(int number) { return id().equals("S" + number); }
    @Override public void displayInfo() { System.out.println(toString() + " | Class " + classId); }
    @Override public String getRole() { return "Student"; }
}

