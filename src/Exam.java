/** Freezes the class subject list when the examination is created. Record accessors return the named fields. */
public record Exam(String id, String title, String classId, java.util.ArrayList<String> subjectIds) implements java.io.Serializable {
    public Exam { subjectIds = new java.util.ArrayList<>(subjectIds); }
    @Override public java.util.ArrayList<String> subjectIds() { return new java.util.ArrayList<>(subjectIds); }
}
