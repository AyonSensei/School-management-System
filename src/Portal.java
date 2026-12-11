import java.util.*;
import java.time.*;
import java.math.BigDecimal;


/** Checks role permissions and dispatches existing portal actions. */
final class Portal {
    final SchoolManagementSystem db;
    final Person user;
    final boolean admin,teacher;

    static String demoOutput = "";
    Portal(SchoolManagementSystem db, Person user){this.db=db;this.user=user;admin=user instanceof Admin;teacher=user instanceof Teacher;}
    static String e(Object v){return SchoolWeb.esc(v);}
    boolean allowed(String group){return admin || (teacher?db.teaches(user.id(),group):((Student)user).classId().equals(group));}
    boolean visible(Student s){return user instanceof Student?user.id().equals(s.id()):allowed(s.classId());}
    String slot(Timetable t){return t.subjectId()+"/"+t.day()+"/"+t.start();}
    static String req(Map<String,String> f,String k){return SchoolWeb.req(f,k);}
    String issuedCode;
    void apply(String action,Map<String,String> f)throws Exception{
        if((action.equals("attendance")||action.equals("mark")) && (admin||teacher)){
            Student s=db.student(req(f,"student"));if(!visible(s))throw new IllegalArgumentException("Choose a student in your class.");
            if(action.equals("mark")){
                Subject sub=db.subject(req(f,"subject"));
                if(teacher&&!sub.teacherId().equals(user.id()))throw new IllegalArgumentException("Choose your assigned subject.");
                db.mark(s,db.exam(req(f,"exam")),sub.id(),Integer.parseInt(req(f,"marks")));
            }else{
                String status=req(f,"status");if(!List.of("P","A").contains(status))throw new IllegalArgumentException("Choose a status.");
                LocalDate day=LocalDate.parse(req(f,"date"));
                if(day.isAfter(LocalDate.now()))throw new IllegalArgumentException("Attendance cannot be recorded for a future date.");
                db.markAttendance(s,day,status.equals("P"));
            }
            return;
        }
        if(action.equals("myusername") && user instanceof SchoolMember student) {
            char[] current = f.getOrDefault("password","").toCharArray();
            try {
                if (!student.accepts(current)) throw new InvalidPasswordException("Incorrect current password.");
                db.changeUsername(student,req(f,"username"));
            } finally { Arrays.fill(current,(char)0); }
            return;
        }
        if(!admin)throw new IllegalArgumentException("This action requires administrator access.");
        switch(action){
            case "demo" -> {
                java.io.PrintStream previous = System.out;
                java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
                try (java.io.PrintStream output = new java.io.PrintStream(bytes, true, java.nio.charset.StandardCharsets.UTF_8)) {
                    System.setOut(output);
                    CourseDemo.show(db);
                } finally { System.setOut(previous); }
                demoOutput = bytes.toString(java.nio.charset.StandardCharsets.UTF_8);
            }
            case "addstudent","addteacher","issuecode" -> {
                SchoolMember member = switch (action) {
                    case "addstudent" -> db.enroll(req(f,"name"),req(f,"class"));
                    case "addteacher" -> db.addTeacher(req(f,"name"));
                    default -> db.member(req(f, f.containsKey("member") ? "member" : "student"));
                };
                issuedCode = member.id() + " / " + member.issueCode();
            }
            case "renamestudent" -> db.renameProfile(db.student(req(f,"student")),req(f,"name"));
            case "renameteacher" -> db.renameProfile(db.teacher(req(f,"teacher")),req(f,"name"));
            case "deletestudent","deleteteacher" -> {
                if(!req(f,"confirm").equals("DELETE"))throw new IllegalArgumentException("Type DELETE to confirm.");
                if(action.equals("deletestudent"))db.deleteStudent(req(f,"student"));else db.deleteTeacher(req(f,"teacher"));
            }
            case "class" -> db.addClass(req(f,"name"));
            case "subject" -> db.addSubject(req(f,"name"),req(f,"class"));
            case "assign" -> db.assign(req(f,"subject"),req(f,"teacher"));
            case "settings" -> db.schoolName=req(f,"name");
            case "contact" -> db.teacher(req(f,"teacher")).contact=f.getOrDefault("contact","").trim();
            case "exam" -> {
                String date=f.getOrDefault("date","");
                if(!date.isBlank())LocalDate.parse(date);
                db.createExam(req(f,"name"),req(f,"class"));
                if(db.examDates==null)db.examDates=new HashMap<>();
                db.examDates.put(db.exams.get(db.exams.size()-1).id(),date);
            }
            case "tuition" -> db.setFee(db.student(req(f,"student")),new BigDecimal(req(f,"amount")));
            case "payment" -> db.pay(db.student(req(f,"student")),new BigDecimal(req(f,"amount")));
            case "schedule" -> db.schedule(req(f,"subject"),DayOfWeek.valueOf(req(f,"day")),LocalTime.parse(req(f,"start")),LocalTime.parse(req(f,"end")));
            case "remove" -> {String key=req(f,"slot");db.routine.removeIf(t->slot(t).equals(key));}
            default -> throw new IllegalArgumentException("Unknown action.");
        }
    }
}
