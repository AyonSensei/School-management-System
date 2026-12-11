import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Predicate;

/** Local browser interface for the existing school service. */
public final class SchoolWeb {
    static final Path DATA = SchoolFiles.DATA;
    static final Map<String,String> sessions = new HashMap<>();
    static final Map<String,String> issuedCodes = new HashMap<>();
    static final int PORT = Integer.getInteger("school.port", 8080);
    static String base() { return "http://127.0.0.1:" + PORT; }
    public static void main(String[] args) throws Exception {
        SchoolFiles.prepare();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", PORT), 0);
        server.createContext("/", SchoolWeb::handle);
        server.start();
        System.out.println("School portal: " + base() + "   |   Ctrl+C to stop");
        if (Arrays.asList(args).contains("--open") && java.awt.Desktop.isDesktopSupported())
            java.awt.Desktop.getDesktop().browse(URI.create(base()));
    }
    static String esc(Object v) { return String.valueOf(v).replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;"); }
    static Map<String,String> parse(String raw) {
        Map<String,String> values = new HashMap<>();
        if (raw != null) for(String pair : raw.split("&")) {
            String[] kv = pair.split("=",2);
            if(kv.length==2) values.put(URLDecoder.decode(kv[0],StandardCharsets.UTF_8), URLDecoder.decode(kv[1],StandardCharsets.UTF_8));
        }
        return values;
    }
    static void reply(HttpExchange x,int code,String html) throws IOException {
        byte[] bytes=html.getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().set("Content-Type","text/html; charset=utf-8");
        x.getResponseHeaders().set("Cache-Control","no-store");
        x.getResponseHeaders().set("Content-Security-Policy","default-src 'self'; style-src 'self'; frame-ancestors 'none'; form-action 'self'");
        x.sendResponseHeaders(code,bytes.length);
        try(OutputStream out=x.getResponseBody()){out.write(bytes);}
    }
    static synchronized void handle(HttpExchange x) throws IOException {
        try {
            if (!("127.0.0.1:"+PORT).equals(x.getRequestHeaders().getFirst("Host"))) {reply(x,403,"Invalid host");return;}
            if(x.getRequestURI().getPath().startsWith("/static/")){web.Views.asset(x);return;}
            if (!x.getRequestURI().getPath().equals("/")) {reply(x,404,"Page not found");return;}
            boolean post=x.getRequestMethod().equals("POST");
            if(post && !base().equals(x.getRequestHeaders().getFirst("Origin"))) {reply(x,403,"Invalid request origin");return;}
            if(!post && !x.getRequestMethod().equals("GET")) {reply(x,405,"Method unavailable");return;}
            byte[] body=post?x.getRequestBody().readNBytes(32769):new byte[0];
            if(body.length>32768){reply(x,413,"Form too large");return;}
            Map<String,String> f=parse(post?new String(body,StandardCharsets.UTF_8):x.getRequestURI().getRawQuery());
            String token="";
            for(String cookie:Objects.toString(x.getRequestHeaders().getFirst("Cookie"),"").split(";"))
                if(cookie.trim().startsWith("school_session=")) token=cookie.trim().substring(15);
            SchoolManagementSystem db=Files.exists(DATA)?SchoolManagementSystem.load(DATA):null;
            Person u=null;
            if(db!=null) for(Person p:db.directory()) if(p.id().equals(sessions.get(token))) u=p;
            String page=f.getOrDefault("page","Overview"), action=f.getOrDefault("action",""), error="";
            try {
                if(post){
                    if(action.equals("logout")){issuedCodes.remove(token);sessions.remove(token);x.getResponseHeaders().add("Set-Cookie","school_session=; Path=/; HttpOnly; SameSite=Strict; Max-Age=0");}
                    else if(u==null){
                        String username=req(f,"name"); char[] password=f.getOrDefault("password","").toCharArray();
                        try {
                            if(db==null && action.equals("setup")) {db=new SchoolManagementSystem(username,new Credential(password));db.save(DATA);}
                            else if(db!=null && action.equals("activate")) {
                                SchoolMember student=db.member(req(f, f.containsKey("member") ? "member" : "student"));
                                if(!student.acceptsCode(req(f,"code")))
                                    throw new InvalidPasswordException("Invalid or expired code. Ask the administrator for a new one.");
                                Credential replacement=new Credential(password);
                                db.changeUsername(student,username);
                                student.completeActivation(replacement);
                                db.save(DATA);
                                sessions.values().removeIf(student.id()::equals);
                            }
                            else if(!action.equals("login") || db==null) throw new IllegalArgumentException("Please sign in.");
                            Person authenticated=db.login(username,password);
                            String key=UUID.randomUUID().toString();sessions.put(key,authenticated.id());
                            x.getResponseHeaders().add("Set-Cookie","school_session="+key+"; Path=/; HttpOnly; SameSite=Strict");
                        } finally {Arrays.fill(password,'\0');}
                    } else {
                        Portal portal=new Portal(db,u);
                        portal.apply(action,f);
                        db.save(DATA);
                        if(portal.issuedCode!=null) issuedCodes.put(token,portal.issuedCode);
                    }
                    x.getResponseHeaders().set("Location","/?page="+URLEncoder.encode(page,StandardCharsets.UTF_8)+(action.equals("login")||action.equals("logout")||action.equals("setup")?"":"&saved=1"));
                    x.sendResponseHeaders(303,-1);return;
                }
            } catch(IOException e){throw e;}
            catch(NumberFormatException e){error="Enter a valid number.";}
            catch(java.time.format.DateTimeParseException e){error="Enter a valid date or time.";}
            catch(Exception e){error=Objects.toString(e.getMessage(),"Check the form.");}
            Map<String,Object> view=u==null?new HashMap<>():PortalData.snapshot(new Portal(db,u));
            if(u instanceof Admin) view.put("issuedCode",issuedCodes.remove(token));
            view.put("activating", db!=null && (action.equals("activate") || f.containsKey("activate")));
            view.put("setup",db==null);
            view.put("notice",error.isEmpty()?(f.containsKey("saved")?"Changes saved.":""):error);
            view.put("error",!error.isEmpty());
            String shell=web.Views.template(u==null?"login":"workspace");
            String module="";
            if(u!=null){
                module=switch(page){
                    case "Students","Teachers" -> "directory";
                    case "Classes","Subjects" -> "catalog";
                    case "Attendance" -> "attendance";
                    case "Results" -> "exams";
                    case "Fees" -> "finance";
                    case "Routine" -> "timetable";
                    case "Reports","Settings","Course demo","Search" -> "tools";
                    default -> "dashboard";
                };
            }
            reply(x,200,shell.replace("{{module}}",u==null?"":web.Views.template(module)).replace("{{data}}",esc(web.Views.json(view))));
        } catch(Exception e){System.err.println(e);reply(x,500,"Could not open the school portal. Check the server window.");}
        finally{x.close();}
    }
    static String req(Map<String,String> f,String k){String v=f.getOrDefault(k,"").trim();if(v.isEmpty())throw new IllegalArgumentException("Please complete "+k+".");return v;}
}
