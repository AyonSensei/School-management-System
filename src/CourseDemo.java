// COURSE: Static initialization, constructor overloading, copy construction and reference semantics.
import java.nio.file.*;
import java.io.*;

/** Small teaching example for copy construction, object references, streams and TCP. */
final class CourseDemo {
    private String text;
    private static final String TITLE;
    static { TITLE = "COURSE DEMO"; }
    CourseDemo() { this("Draft report"); }
    CourseDemo(String text) { this.text = text; }
    CourseDemo(CourseDemo other) { this(other.text); }

    private static void revise(CourseDemo draft) {
        draft.text = "Revised report";
        draft = new CourseDemo("New local reference");
        System.out.println("Inside revise after reassignment: " + draft.text);
    }
    static void show(SchoolManagementSystem school) throws Exception {
        System.out.println(TITLE + " | Copy constructor and pass-by-value");
        CourseDemo original = new CourseDemo();
        CourseDemo copy = new CourseDemo(original);
        revise(copy);
        System.out.println("Original: " + original.text + " | Copy: " + copy.text);
        System.out.println("Polymorphism | Person[] calling the role override on each object");
        StringBuilder report = new StringBuilder();
        for (Person p : school.directory()) {
            p.displayInfo();
            report.append(p.id()).append(" | ").append(p.getRole()).append('\n');
        }
        Payable balance = FeePayment.openingBalance("DEMO", java.math.BigDecimal.TEN);
        Payable receipt = balance.makePayment(2.50);
        System.out.println("Payable demo | 10.00 minus 2.50 | Due " + receipt.calculateDue());
        try (BufferedWriter out = Files.newBufferedWriter(Path.of("directory-report.txt"))) { out.write(report.toString()); }
        System.out.println("Buffered character export: directory-report.txt");
        ReportDesk.preview(report.toString());
    }
}

