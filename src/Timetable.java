/** Stores a weekly lesson with an exclusive end time. Record accessors return the named fields. */
public record Timetable(String classId, String teacherId, String subjectId, java.time.DayOfWeek day, java.time.LocalTime start, java.time.LocalTime end) implements java.io.Serializable {

}
