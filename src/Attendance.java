/** Stores one student's status on one date. Record accessors return the named fields. */
public record Attendance(String studentId, java.time.LocalDate date, boolean present) implements java.io.Serializable {

}
