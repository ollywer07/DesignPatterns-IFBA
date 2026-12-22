package server;

import builder.IBuilder;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import decorator.PizzaOriginal;
import factory.IFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

/** API HTTP dos exemplos Java. A página em web/ consome estas rotas. */
public class ApiServer {
    private static final int PORTA = 8080;
    private static final int LIMITE = 100_000;

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORTA), 0);
        server.createContext("/api/health", ApiServer::health);
        server.createContext("/api/decorator", ApiServer::decorator);
        server.createContext("/api/abstract-factory", exchange -> fabrica(exchange, false));
        server.createContext("/api/singleton", exchange -> fabrica(exchange, true));
        server.createContext("/", ApiServer::estatico);
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
        System.out.println("API Java em http://localhost:" + PORTA);
    }

    private static void health(HttpExchange exchange) throws IOException {
        if (preflight(exchange)) {
            return;
        }
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            json(exchange, 405, erro("use GET"));
            return;
        }
        json(exchange, 200, "{\"runtime\":\"java\",\"status\":\"ok\"}");
    }

    private static void decorator(HttpExchange exchange) throws IOException {
        if (preflight(exchange)) {
            return;
        }
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            json(exchange, 405, erro("use POST"));
            return;
        }
        try {
            Map<String, Object> corpo = Json.object(lerCorpo(exchange));
            int camadas = corpo.containsKey("camadas") ? Json.integer(corpo, "camadas", 1) : 1;
            PizzaOriginal.Resultado resultado = PizzaOriginal.preparar(camadas);
            StringBuilder sb = new StringBuilder();
            sb.append('{');
            campo(sb, "runtime", "java", true);
            campo(sb, "padrao", "Decorator", true);
            campo(sb, "fonte", "Decorator/src/PizzaSimples.java + PresuntoDecorator.java", true);
            sb.append("\"camadas\":").append(resultado.camadas()).append(',');
            campo(sb, "estrutura", resultado.estrutura(), true);
            campo(sb, "saida", resultado.saida(), true);
            sb.append("\"passos\":").append(lista(resultado.passos()));
            sb.append('}');
            json(exchange, 200, sb.toString());
        } catch (IllegalArgumentException e) {
            json(exchange, 400, erro(e.getMessage()));
        } catch (Exception e) {
            json(exchange, 500, erro(e.getMessage() == null ? "falha ao preparar a pizza" : e.getMessage()));
        }
    }

    private static void fabrica(HttpExchange exchange, boolean usarSingleton) throws IOException {
        if (preflight(exchange)) {
            return;
        }
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            json(exchange, 405, erro("use POST"));
            return;
        }
        try {
            Map<String, Object> corpo = Json.object(lerCorpo(exchange));
            String linguagem = normalizar(Json.str(corpo, "linguagem", "java"));
            if (linguagem == null) {
                json(exchange, 400, erro("linguagem deve ser java ou cpp"));
                return;
            }
            String codigo = Json.str(corpo, "codigo", "");
            if (codigo.length() > 20_000) {
                json(exchange, 400, erro("código grande demais"));
                return;
            }
            if (codigo.isBlank()) {
                codigo = codigoPadrao(linguagem);
            }

            IFactory primeira = criar(linguagem, usarSingleton);
            IFactory segunda = criar(linguagem, usarSingleton);
            IBuilder builder = primeira.createBuilder();
            String arquivo = "cpp".equals(linguagem) ? "Main.cpp" : "ArquivoHighlighter.java";
            String padrao = usarSingleton ? "Singleton" : "Abstract Factory";
            String fonte = usarSingleton
                    ? "Singleton/src/JavaFactory.java + CFactory.java"
                    : "AbstractFactory/src/JavaFactory.java + CFactory.java";

            StringBuilder sb = new StringBuilder();
            sb.append('{');
            campo(sb, "runtime", "java", true);
            campo(sb, "padrao", padrao, true);
            campo(sb, "fonte", fonte, true);
            campo(sb, "linguagem", linguagem, true);
            campo(sb, "fabrica", primeira.nome(), true);
            campo(sb, "extensao", primeira.suportedExtension(), true);
            campo(sb, "instancia", primeira.instanceId(), true);
            campo(sb, "segundaInstancia", segunda.instanceId(), true);
            sb.append("\"mesmaInstancia\":").append(primeira.instanceId().equals(segunda.instanceId())).append(',');
            campo(sb, "compilacao", builder.mensagem(), true);
            campo(sb, "comando", builder.comando(arquivo), true);
            sb.append("\"executado\":false,");
            campo(sb, "destaqueHtml", primeira.createSyntaxHighlighter(codigo), false);
            sb.append('}');
            json(exchange, 200, sb.toString());
        } catch (IllegalArgumentException e) {
            json(exchange, 400, erro(e.getMessage()));
        } catch (Exception e) {
            json(exchange, 500, erro(e.getMessage() == null ? "falha na fábrica" : e.getMessage()));
        }
    }

    private static IFactory criar(String linguagem, boolean usarSingleton) {
        if ("cpp".equals(linguagem)) {
            return usarSingleton ? singleton.CFactory.getInstance() : new abstractfactory.CFactory();
        }
        return usarSingleton ? singleton.JavaFactory.getInstance() : new abstractfactory.JavaFactory();
    }

    private static String normalizar(String linguagem) {
        String valor = linguagem == null ? "java" : linguagem.trim().toLowerCase();
        if (valor.equals("c") || valor.equals("cpp") || valor.equals("c++")) {
            return "cpp";
        }
        if (valor.equals("java")) {
            return "java";
        }
        return null;
    }

    private static String codigoPadrao(String linguagem) {
        if ("cpp".equals(linguagem)) {
            return "#include<stdio.h>\n\nint main () {\n\n\tprintf(\"Hello World C++\");\n}\n";
        }
        return """
                public class ArquivoHighlighter {

                \tpublic static void main(String[] args) {
                \t\tSystem.out.println("Hello World Java");

                \t}

                }
                """;
    }

    private static void estatico(HttpExchange exchange) throws IOException {
        if (preflight(exchange)) {
            return;
        }
        String caminho = exchange.getRequestURI().getPath();
        String relativo = switch (caminho) {
            case "/", "/index.html" -> "web/index.html";
            case "/styles.css" -> "web/styles.css";
            case "/app.js" -> "web/app.js";
            default -> null;
        };
        if (relativo == null) {
            json(exchange, 404, erro("não encontrado"));
            return;
        }
        Path arquivo = Path.of(relativo);
        if (!Files.isRegularFile(arquivo)) {
            json(exchange, 404, erro("arquivo da página ausente: " + relativo));
            return;
        }
        byte[] bytes = Files.readAllBytes(arquivo);
        String tipo = relativo.endsWith(".css")
                ? "text/css; charset=utf-8"
                : relativo.endsWith(".js")
                ? "text/javascript; charset=utf-8"
                : "text/html; charset=utf-8";
        enviar(exchange, 200, tipo, bytes);
    }

    private static String lerCorpo(HttpExchange exchange) throws IOException {
        String tamanho = exchange.getRequestHeaders().getFirst("Content-Length");
        if (tamanho != null) {
            try {
                if (Long.parseLong(tamanho) > LIMITE) {
                    throw new IllegalArgumentException("corpo grande demais");
                }
            } catch (NumberFormatException ignored) {
                throw new IllegalArgumentException("Content-Length inválido");
            }
        }
        try (InputStream in = exchange.getRequestBody()) {
            byte[] bytes = in.readNBytes(LIMITE + 1);
            if (bytes.length > LIMITE) {
                throw new IllegalArgumentException("corpo grande demais");
            }
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    private static boolean preflight(HttpExchange exchange) throws IOException {
        if (!"OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            return false;
        }
        enviar(exchange, 204, "text/plain; charset=utf-8", new byte[0]);
        return true;
    }

    private static void json(HttpExchange exchange, int status, String corpo) throws IOException {
        enviar(exchange, status, "application/json; charset=utf-8", corpo.getBytes(StandardCharsets.UTF_8));
    }

    private static void enviar(HttpExchange exchange, int status, String tipo, byte[] bytes) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", tipo);
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        exchange.getResponseHeaders().set("Cache-Control", "no-cache");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    private static String erro(String mensagem) {
        return "{\"erro\":" + Json.quote(mensagem) + "}";
    }

    private static void campo(StringBuilder sb, String chave, String valor, boolean virgula) {
        sb.append('"').append(chave).append("\":").append(Json.quote(valor));
        if (virgula) {
            sb.append(',');
        }
    }

    private static String lista(List<String> itens) {
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        for (int i = 0; i < itens.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(Json.quote(itens.get(i)));
        }
        sb.append(']');
        return sb.toString();
    }
}
