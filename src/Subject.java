/** A subject belongs to one class and can have one assigned teacher. */
public final class Subject implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private final String id, title, classId;
    private String teacherId = "";
    public Subject(String id, String title, String classId) {
        this.id = id;
        this.title = title;
        this.classId = classId;
    }
    public String id() { return id; }
    public String title() { return title; }
    public String classId() { return classId; }
    public String teacherId() { return teacherId; }
    public void assign(String teacher) { teacherId = teacher; }
}
