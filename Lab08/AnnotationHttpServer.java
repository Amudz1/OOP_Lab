import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@interface Controller {
}

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@interface Route {
    String path();
    String method() default "GET";
}

class HttpResponse {
    final int status;
    final String contentType;
    final String body;

    HttpResponse(int status, String contentType, String body) {
        this.status = status;
        this.contentType = contentType;
        this.body = body;
    }
}

@Controller
class AppController {
    private final List<String> tasks = new ArrayList<>();

    public AppController() {
        tasks.add("Изучить сокеты в Java");
        tasks.add("Разобраться с рефлексией и аннотациями");
    }

    @Route(path = "/", method = "GET")
    public HttpResponse index(String body) {
        String html = "<!DOCTYPE html><html lang='ru'><head><meta charset='UTF-8'><title>HTTP Server</title></head>"
                + "<body><h1>HTTP-сервер на сокетах</h1>"
                + "<p>Доступные маршруты: /hello, /time, /tasks (GET и POST)</p></body></html>";
        return new HttpResponse(200, "text/html; charset=UTF-8", html);
    }

    @Route(path = "/hello", method = "GET")
    public HttpResponse hello(String body) {
        return new HttpResponse(200, "text/plain; charset=UTF-8", "Привет от самописного HTTP-сервера!");
    }

    @Route(path = "/time", method = "GET")
    public HttpResponse time(String body) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return new HttpResponse(200, "application/json; charset=UTF-8", "{\"time\":\"" + now + "\"}");
    }

    @Route(path = "/tasks", method = "GET")
    public HttpResponse getTasks(String body) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < tasks.size(); i++) {
            if (i > 0) json.append(",");
            String escaped = tasks.get(i).replace("\"", "\\\"");
            json.append("{\"id\":").append(i + 1).append(",\"title\":\"").append(escaped).append("\"}");
        }
        json.append("]");
        return new HttpResponse(200, "application/json; charset=UTF-8", json.toString());
    }

    @Route(path = "/tasks", method = "POST")
    public HttpResponse addTask(String body) {
        String title = body == null ? "" : body.trim();
        if (title.isEmpty()) {
            return new HttpResponse(400, "application/json; charset=UTF-8", "{\"error\":\"Пустое тело запроса\"}");
        }
        tasks.add(title);
        return new HttpResponse(201, "application/json; charset=UTF-8",
                "{\"status\":\"created\",\"count\":" + tasks.size() + "}");
    }
}

class Router {
    private final Object controller;
    private final Map<String, Method> routes = new HashMap<>();

    public Router(Object controller) {
        this.controller = controller;
        Class<?> clazz = controller.getClass();
        if (clazz.isAnnotationPresent(Controller.class)) {
            for (Method m : clazz.getDeclaredMethods()) {
                if (m.isAnnotationPresent(Route.class)) {
                    Route route = m.getAnnotation(Route.class);
                    String key = route.method().toUpperCase() + " " + route.path();
                    routes.put(key, m);
                }
            }
        }
    }

    public HttpResponse dispatch(String method, String path, String body) {
        String key = method.toUpperCase() + " " + path;
        Method handler = routes.get(key);
        if (handler == null) {
            return new HttpResponse(404, "text/plain; charset=UTF-8", "404 Not Found");
        }
        try {
            return (HttpResponse) handler.invoke(controller, body);
        } catch (Exception e) {
            return new HttpResponse(500, "text/plain; charset=UTF-8", "500 Internal Server Error");
        }
    }
}

public class AnnotationHttpServer {
    public static void main(String[] args) throws IOException {
        int port = 8080;
        Router router = new Router(new AppController());

        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("HTTP-сервер запущен на http://localhost:" + port);
            while (true) {
                try (Socket socket = server.accept()) {
                    handleClient(socket, router);
                } catch (IOException ex) {
                    System.out.println("Ошибка обработки клиента: " + ex.getMessage());
                }
            }
        }
    }

    private static void handleClient(Socket socket, Router router) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        OutputStream out = socket.getOutputStream();

        String requestLine = in.readLine();
        if (requestLine == null || requestLine.isEmpty()) {
            return;
        }

        String[] parts = requestLine.split(" ");
        String method = parts.length > 0 ? parts[0] : "GET";
        String path = parts.length > 1 ? parts[1] : "/";

        int contentLength = 0;
        String header;
        while ((header = in.readLine()) != null && !header.isEmpty()) {
            if (header.toLowerCase().startsWith("content-length:")) {
                contentLength = Integer.parseInt(header.substring("content-length:".length()).trim());
            }
        }

        String body = "";
        if (contentLength > 0) {
            char[] buf = new char[contentLength];
            int read = in.read(buf, 0, contentLength);
            if (read > 0) {
                body = new String(buf, 0, read);
            }
        }

        HttpResponse resp = router.dispatch(method, path, body);
        byte[] bodyBytes = resp.body.getBytes(StandardCharsets.UTF_8);

        String statusText = switch (resp.status) {
            case 200 -> "OK";
            case 201 -> "Created";
            case 400 -> "Bad Request";
            case 404 -> "Not Found";
            default -> "Internal Server Error";
        };

        String headers = "HTTP/1.1 " + resp.status + " " + statusText + "\r\n"
                + "Content-Type: " + resp.contentType + "\r\n"
                + "Content-Length: " + bodyBytes.length + "\r\n"
                + "Connection: close\r\n\r\n";

        out.write(headers.getBytes(StandardCharsets.UTF_8));
        out.write(bodyBytes);
        out.flush();
    }
}
