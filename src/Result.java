/** Stores one subject mark for one student and exam. Record accessors return the named fields. */
public record Result(String studentId, String examId, String subjectId, int marks) implements java.io.Serializable {

}
