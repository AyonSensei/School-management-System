// COURSE: ArrayList storage, overloaded register methods, polymorphic directory and buffered file I/O.
import java.io.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.*;
import java.util.*;

/** Owns the school records. The menu delegates relationship and validation rules here. */
public final class SchoolManagementSystem implements Serializable {
    private static final long serialVersionUID = 1L;
    private int serial = 1;
    Admin admin;
    String schoolName;
    Map<String,String> examDates;
    private final ArrayList<Student> students = new ArrayList<>();
    private final ArrayList<Teacher> teachers = new ArrayList<>();
    final ArrayList<SchoolClass> classes = new ArrayList<>();
    final ArrayList<Subject> subjects = new ArrayList<>();
    final ArrayList<Attendance> attendance = new ArrayList<>();
    final ArrayList<Exam> exams = new ArrayList<>();
    final ArrayList<Result> results = new ArrayList<>();
    final ArrayList<Tuition> bills = new ArrayList<>();
    final ArrayList<FeePayment> payments = new ArrayList<>();
    final ArrayList<Timetable> routine = new ArrayList<>();

    public SchoolManagementSystem(String username, Credential password) {
        if (!username.matches("[A-Za-z][A-Za-z0-9_]{2,29}") || username.matches("(?i)[st][0-9]+"))
            throw new IllegalArgumentException("Use 3-30 letters, digits or underscores, starting with a letter. Student and teacher IDs are reserved.");
        admin = new Admin(username, "Administrator", password);
    }
    private String next(String prefix) { return prefix + serial++; }
    /** A polymorphic array lets login work identically for every role. */
    Person[] directory() {
        ArrayList<Person> people = new ArrayList<>();
        people.add(admin);
        people.addAll(teachers);
        people.addAll(students);
        return people.toArray(new Person[0]);
    }
    private String loginName(Person p) {
        return p instanceof SchoolMember s ? s.username() : p.name();
    }
    Person login(String username, char[] password) throws InvalidPasswordException {
        Person match = null;
        for (Person p : directory()) {
            // Existing IDs remain a fallback, including for old duplicate names.
            if (p.id().equalsIgnoreCase(username)) {
                if (p.accepts(password)) return p;
                throw new InvalidPasswordException("Incorrect username or password.");
            }
        }
        for (Person p : directory()) {
            if (p instanceof Admin || !loginName(p).equalsIgnoreCase(username)) continue;
            if (match != null) throw new InvalidPasswordException("Shared name. Use your school ID or ask the admin to update your name.");
            match = p;
        }
        if (match != null && match.accepts(password)) return match;
        throw new InvalidPasswordException("Incorrect username or password.");
    }
    private void checkLoginName(String name, Person self) {
        String value = name.trim();
        if (value.isEmpty() || value.equals("0") || value.matches("(?i)[st][0-9]+") || value.equalsIgnoreCase(admin.id()))
            throw new IllegalArgumentException("Choose a name different from a reserved login.");
        for (Person other : directory())
            if (other != self && !(other instanceof Admin) && loginName(other).equalsIgnoreCase(value))
                throw new IllegalArgumentException("That login name is taken. Choose a different username.");
    }
    void renameProfile(Person p, String name) {
        if (!(p instanceof SchoolMember)) checkLoginName(name, p);
        p.rename(name);
    }
    /** Overloaded registration dispatches by profile type. */
    void register(Student student) { students.add(student); }
    void register(Teacher teacher) { teachers.add(teacher); }
    private void validateUsername(String username) {
        if (!username.matches("[a-z][a-z0-9]*"))
            throw new IllegalArgumentException("Username must start with a lowercase letter and contain only lowercase letters and digits.");
    }
    void changeUsername(SchoolMember student, String username) {
        validateUsername(username);
        checkLoginName(username, student);
        student.setUsername(username);
    }
    Student enroll(String name, String group) {
        group(group);
        Student s = new Student(next("S"), name, group);
        register(s);
        return s;
    }
    SchoolMember member(String id) {
        for (Person p : directory()) if (p instanceof SchoolMember m && m.id().equalsIgnoreCase(id)) return m;
        throw new IllegalArgumentException("Invalid school ID or code.");
    }
    Teacher addTeacher(String name) {
        Teacher t = new Teacher(next("T"), name);
        register(t);
        return t;
    }
    Student student(String id) throws StudentNotFoundException {
        for (Student s : students) if (s.id().equals(id)) return s;
        throw new StudentNotFoundException("Student ID not found.");
    }
    Teacher teacher(String id) {
        for (Teacher t : teachers) if (t.id().equals(id)) return t;
        throw new IllegalArgumentException("Teacher ID not found.");
    }
    /** Empty query lists all. Otherwise match an ID or part of a name. */
    String search(boolean studentList, String query) {
        int number;
        try { number = Integer.parseInt(query); }
        catch (NumberFormatException ignored) { number = -1; }
        StringBuilder out = new StringBuilder();
        for (Person p : directory()) {
            if (studentList ? !(p instanceof Student) : !(p instanceof Teacher)) continue;
            if ((p instanceof Searchable profile && profile.searchById(number)) || p.id().equalsIgnoreCase(query) || p.name().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)))
                out.append(p).append(p instanceof Student s ? " | " + group(s.classId()).name() : "").append('\n');
        }
        return out.length() == 0 ? "No matching records.\n" : out.toString();
    }
    /** Delete dependent student records as one change after confirmation in the UI. */
    void deleteStudent(String id) throws StudentNotFoundException {
        students.remove(student(id));
        attendance.removeIf(a -> a.studentId().equals(id));
        results.removeIf(r -> r.studentId().equals(id));
        bills.removeIf(b -> b.studentId().equals(id));
        payments.removeIf(p -> p.studentId().equals(id));
    }
    void deleteTeacher(String id) {
        teachers.remove(teacher(id));
        routine.removeIf(t -> t.teacherId().equals(id));
        for (Subject s : subjects) if (s.teacherId().equals(id)) s.assign("");
    }
    SchoolClass group(String id) {
        return classes.stream().filter(c -> c.id().equals(id)).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Class ID not found."));
    }
    SchoolClass addClass(String name) {
        if (classes.stream().anyMatch(c -> c.name().equalsIgnoreCase(name))) throw new IllegalArgumentException("Class already exists.");
        SchoolClass c = new SchoolClass(next("C"), name);
        classes.add(c);
        return c;
    }
    Subject subject(String id) {
        return subjects.stream().filter(s -> s.id().equals(id)).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Subject ID not found."));
    }
    void addSubject(String title, String group) {
        group(group);
        if (subjects.stream().anyMatch(s -> s.classId().equals(group) && s.title().equalsIgnoreCase(title)))
            throw new IllegalArgumentException("Subject already exists in this class.");
        subjects.add(new Subject(next("U"), title, group));
    }
    void assign(String subjectId, String teacherId) {
        Subject s = subject(subjectId);
        teacher(teacherId);
        if (!s.teacherId().equals(teacherId) && routine.stream().anyMatch(t -> t.subjectId().equals(subjectId)))
            throw new IllegalArgumentException("Remove this subject's routine slots before changing its teacher.");
        s.assign(teacherId);
    }
    boolean teaches(String teacherId, String classId) {
        return subjects.stream().anyMatch(s -> s.classId().equals(classId) && s.teacherId().equals(teacherId));
    }
    void markAttendance(Student s, LocalDate date, boolean present) {
        attendance.removeIf(a -> a.studentId().equals(s.id()) && a.date().equals(date));
        attendance.add(new Attendance(s.id(), date, present));
    }
    String history(Student s) {
        StringBuilder out = new StringBuilder(s.name() + " | " + s.id() + "\n");
        int count = 0, present = 0;
        for (Attendance a : attendance.stream().sorted(Comparator.comparing(Attendance::date)).toList()) {
            if (!a.studentId().equals(s.id())) continue;
            count++;
            if (a.present()) present++;
            out.append(a.date()).append(a.present() ? "  Present\n" : "  Absent\n");
        }
        return out + "Present " + present + " of " + count + " recorded days.";
    }
    void createExam(String title, String group) {
        group(group);
        ArrayList<String> ids = new ArrayList<>();
        for (Subject s : subjects) if (s.classId().equals(group)) ids.add(s.id());
        if (ids.isEmpty()) throw new IllegalArgumentException("Add at least one subject to this class first.");
        exams.add(new Exam(next("E"), title, group, ids));
    }
    Exam exam(String id) {
        return exams.stream().filter(e -> e.id().equals(id)).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Exam ID not found."));
    }
    void mark(Student s, Exam exam, String subjectId, int value) throws InvalidMarksException {
        if (value < 0 || value > 100) throw new InvalidMarksException("Marks must be whole numbers from 0 to 100.");
        if (!s.classId().equals(exam.classId()) || !exam.subjectIds().contains(subjectId))
            throw new IllegalArgumentException("Student and subject must belong to this exam.");
        results.removeIf(r -> r.studentId().equals(s.id()) && r.examId().equals(exam.id()) && r.subjectId().equals(subjectId));
        results.add(new Result(s.id(), exam.id(), subjectId, value));
    }
    static String grade(double mark) {
        if (mark >= 80) return "A+";
        if (mark >= 70) return "A";
        if (mark >= 60) return "A-";
        if (mark >= 50) return "B";
        if (mark >= 40) return "C";
        if (mark >= 33) return "D";
        return "F";
    }
    static double points(int mark) {
        return switch (grade(mark)) {
            case "A+" -> 5.0;
            case "A"  -> 4.0;
            case "A-" -> 3.5;
            case "B"  -> 3.0;
            case "C"  -> 2.0;
            case "D"  -> 1.0;
            default   -> 0.0;
        };
    }
    String marksheet(Student s, Exam exam) {
        if (!s.classId().equals(exam.classId())) throw new IllegalArgumentException("Exam belongs to another class.");
        StringBuilder out = new StringBuilder("MARKSHEET | " + s.name() + " | " + exam.title() + "\n");
        int total = 0, count = 0;
        double earned = 0;
        for (String id : exam.subjectIds()) {
            Result mark = results.stream().filter(r -> r.studentId().equals(s.id()) && r.examId().equals(exam.id()) && r.subjectId().equals(id)).findFirst().orElse(null);
            out.append(subject(id).title()).append(" | ");
            if (mark == null) { out.append("Pending\n"); continue; }
            total += mark.marks();
            earned += points(mark.marks());
            count++;
            out.append(mark.marks()).append("/100 | ").append(grade(mark.marks())).append('\n');
        }
        if (count != exam.subjectIds().size()) return out + "Incomplete | " + count + "/" + exam.subjectIds().size() + " subjects marked.";
        return out + String.format(Locale.ROOT, "Total %d/%d | Grade %s | GPA %.2f/5.00", total, count * 100, grade((double) total / count), earned / count);
    }
    BigDecimal paid(Student s) {
        return payments.stream().filter(p -> p.studentId().equals(s.id())).map(FeePayment::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    BigDecimal billed(Student s) {
        return bills.stream().filter(b -> b.studentId().equals(s.id())).map(Tuition::amount).findFirst().orElse(BigDecimal.ZERO);
    }
    private static void money(BigDecimal value) throws InvalidFeeException {
        if (value.signum() < 0 || value.stripTrailingZeros().scale() > 2) throw new InvalidFeeException("Enter a non-negative amount with at most two decimal places.");
    }
    void setFee(Student s, BigDecimal value) throws InvalidFeeException {
        money(value);
        if (value.compareTo(paid(s)) < 0) throw new InvalidFeeException("Fee cannot be less than payments already received.");
        bills.removeIf(b -> b.studentId().equals(s.id()));
        bills.add(new Tuition(s.id(), value));
    }
    void pay(Student s, BigDecimal value) throws InvalidFeeException {
        FeePayment balance = FeePayment.openingBalance(s.id(), billed(s).subtract(paid(s)));
        payments.add(balance.makePayment(value));
    }
    String statement(Student s) {
        StringBuilder out = new StringBuilder("PAYMENTS | " + s.name() + "\n");
        for (FeePayment p : payments) if (p.studentId().equals(s.id())) out.append(p.date()).append(" | ").append(p.amount()).append('\n');
        return out + "Tuition " + billed(s) + " | Paid " + paid(s) + " | Due " + billed(s).subtract(paid(s));
    }
    void schedule(String subjectId, DayOfWeek day, LocalTime start, LocalTime end) {
        Subject s = subject(subjectId);
        if (s.teacherId().isEmpty()) throw new IllegalArgumentException("Assign a teacher first.");
        if (!start.isBefore(end)) throw new IllegalArgumentException("End must be later than start.");
        for (Timetable t : routine) {
            if (t.day() == day && (t.teacherId().equals(s.teacherId()) || t.classId().equals(s.classId()))
                && start.isBefore(t.end()) && t.start().isBefore(end)) throw new IllegalArgumentException("Teacher or class already has a lesson at that time.");
        }
        routine.add(new Timetable(s.classId(), s.teacherId(), subjectId, day, start, end));
    }
    /** Buffered binary storage with a staged write. Keep school.dat alongside the launcher. */
    void save(Path path) throws IOException {
        Path tmp = Files.createTempFile(path.toAbsolutePath().getParent(), "school-", ".tmp");
        try {
            try (ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(Files.newOutputStream(tmp)))) { out.writeObject(this); }
            try { Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (AtomicMoveNotSupportedException e) { Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(tmp); }
    }
    static SchoolManagementSystem load(Path path) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(Files.newInputStream(path)))) { return (SchoolManagementSystem) in.readObject(); }
    }
}

