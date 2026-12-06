import java.util.*;
import java.time.*;
/** Role-scoped snapshot for web views. References and totals come from the school service. */
final class PortalData {
    static List<Object> row(Object... values){return Arrays.asList(values);}
    static Map<String,Object> snapshot(Portal p){
        var db=p.db; var out=new LinkedHashMap<String,Object>();
        out.put("user",row(p.user.id(),p.user.name(),p.user.getRole()));out.put("today",LocalDate.now());out.put("school",db.schoolName==null?"Schoolhouse Academy":db.schoolName);
        for(String k:List.of("students","teachers","classes","subjects","attendance","exams","sheets","payments","routine"))out.put(k,new ArrayList<>());
        Set<String> kids=new HashSet<>(), instructors=new HashSet<>();
        for(var c:db.classes)if(p.allowed(c.id()))add(out,"classes",c.id(),c.name());
        for(var s:db.subjects)if(p.allowed(s.classId())){
            instructors.add(s.teacherId());add(out,"subjects",s.id(),s.title(),s.classId(),s.teacherId());
        }
        for(var person:db.directory()){
            if(person instanceof Teacher t && (p.admin||p.user.id().equals(t.id())||instructors.contains(t.id())))add(out,"teachers",t.id(),t.name(),p.admin||p.user.id().equals(t.id())?Objects.toString(t.contact,""):"",p.admin||p.user.id().equals(t.id())?t.username():"");
            if(person instanceof Student s && p.visible(s)){
                kids.add(s.id());add(out,"students",s.id(),s.name(),s.classId(),p.teacher?null:db.billed(s),p.teacher?null:db.paid(s),s.username());
                for(var ex:db.exams)if(ex.classId().equals(s.classId()))add(out,"sheets",s.id(),ex.id(),db.marksheet(s,ex));
            }
        }
        for(var a:db.attendance)if(kids.contains(a.studentId()))add(out,"attendance",a.studentId(),a.date(),a.present());
        for(var ex:db.exams)if(p.allowed(ex.classId()))add(out,"exams",ex.id(),ex.title(),ex.classId(),ex.subjectIds(),db.examDates==null?"":db.examDates.getOrDefault(ex.id(),""));
        if(!p.teacher)for(var f:db.payments)if(kids.contains(f.studentId()))add(out,"payments",f.studentId(),f.date(),f.amount());
        for(var t:db.routine)if(p.allowed(t.classId())&&(!p.teacher||t.teacherId().equals(p.user.id())))add(out,"routine",t.classId(),t.subjectId(),t.teacherId(),t.day(),t.start(),t.end(),p.slot(t));
        if(p.admin)out.put("demo",Portal.demoOutput);
        return out;
    }
    @SuppressWarnings("unchecked")
    private static void add(Map<String,Object> m,String key,Object... cells){((List<Object>)m.get(key)).add(row(cells));}
}
