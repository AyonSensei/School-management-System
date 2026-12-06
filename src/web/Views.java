package web;
import com.sun.net.httpserver.HttpExchange;
import java.nio.file.*;
import java.io.*;
import java.util.*;
import java.nio.charset.StandardCharsets;

/** Serves the local asset tree and reads trusted HTML templates. */
public final class Views {
    public static String template(String name) throws IOException {
        return Files.readString(Path.of("web","templates",name+".html"));
    }
    public static void asset(HttpExchange x) throws IOException {
        Path root=Path.of("web","static").toAbsolutePath().normalize();
        Path file=root.resolve(x.getRequestURI().getPath().substring(8)).normalize();
        if (!file.startsWith(root) || !Files.isRegularFile(file)) {x.sendResponseHeaders(404,-1);return;}
        String name=file.toString();
        String type=name.endsWith(".css")?"text/css":name.endsWith(".js")?"text/javascript":name.endsWith(".svg")?"image/svg+xml":"text/plain";
        x.getResponseHeaders().set("Content-Type",type+"; charset=utf-8");
        x.getResponseHeaders().set("X-Content-Type-Options","nosniff");
        byte[] data=Files.readAllBytes(file);x.sendResponseHeaders(200,data.length);
        x.getResponseBody().write(data);
    }
    public static String json(Object v) {
        if(v==null)return "null";
        if(v instanceof Number || v instanceof Boolean)return v.toString();
        if(v instanceof Map<?,?> m){StringJoiner j=new StringJoiner(",","{","}");m.forEach((k,x)->j.add(json(k)+":"+json(x)));return j.toString();}
        if(v instanceof Collection<?> c){StringJoiner j=new StringJoiner(",","[","]");for(Object x:c)j.add(json(x));return j.toString();}
        StringBuilder b=new StringBuilder("\"");
        for(char ch:v.toString().toCharArray())switch(ch){
            case '\\','"' -> b.append('\\').append(ch);
            default -> {if(ch<32)b.append(String.format("\\u%04x",(int)ch));else b.append(ch);}
        }
        return b.append('"').toString();
    }
}
