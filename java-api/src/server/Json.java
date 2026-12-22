package server;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Leitor mínimo de JSON, só para os corpos pequenos desta API. */
public final class Json {
    private final String s;
    private int i;

    private Json(String s) {
        this.s = s;
    }

    public static Object parse(String raw) {
        Json parser = new Json(raw == null ? "" : raw.trim());
        Object valor = parser.readValue();
        parser.skip();
        if (parser.i != parser.s.length()) {
            throw new IllegalArgumentException("JSON inválido");
        }
        return valor;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> object(String raw) {
        if (raw == null || raw.isBlank()) {
            return new LinkedHashMap<>();
        }
        Object valor = parse(raw);
        if (!(valor instanceof Map<?, ?> mapa)) {
            throw new IllegalArgumentException("Esperado objeto JSON");
        }
        return (Map<String, Object>) mapa;
    }

    public static String str(Map<String, Object> objeto, String chave, String fallback) {
        Object valor = objeto.get(chave);
        if (valor == null) {
            return fallback;
        }
        return String.valueOf(valor);
    }

    public static int integer(Map<String, Object> objeto, String chave, int fallback) {
        Object valor = objeto.get(chave);
        if (valor instanceof Number numero) {
            return numero.intValue();
        }
        if (valor instanceof String texto) {
            try {
                return Integer.parseInt(texto.trim());
            } catch (NumberFormatException e) {
                return fallback;
            }
        }
        return fallback;
    }

    public static String quote(String value) {
        if (value == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder(value.length() + 2);
        sb.append('"');
        for (int k = 0; k < value.length(); k++) {
            char c = value.charAt(k);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
        return sb.toString();
    }

    private Object readValue() {
        skip();
        if (i >= s.length()) {
            throw new IllegalArgumentException("JSON vazio");
        }
        char c = s.charAt(i);
        if (c == '{') {
            return readObject();
        }
        if (c == '[') {
            return readArray();
        }
        if (c == '"') {
            return readString();
        }
        if (c == 't' || c == 'f') {
            return readBool();
        }
        if (c == 'n') {
            return readNull();
        }
        if (c == '-' || Character.isDigit(c)) {
            return readNumber();
        }
        throw new IllegalArgumentException("JSON inválido na posição " + i);
    }

    private Map<String, Object> readObject() {
        expect('{');
        Map<String, Object> mapa = new LinkedHashMap<>();
        skip();
        if (peek('}')) {
            i++;
            return mapa;
        }
        while (true) {
            String chave = readString();
            skip();
            expect(':');
            mapa.put(chave, readValue());
            skip();
            if (peek('}')) {
                i++;
                break;
            }
            expect(',');
        }
        return mapa;
    }

    private List<Object> readArray() {
        expect('[');
        List<Object> lista = new ArrayList<>();
        skip();
        if (peek(']')) {
            i++;
            return lista;
        }
        while (true) {
            lista.add(readValue());
            skip();
            if (peek(']')) {
                i++;
                break;
            }
            expect(',');
        }
        return lista;
    }

    private String readString() {
        expect('"');
        StringBuilder sb = new StringBuilder();
        while (i < s.length()) {
            char c = s.charAt(i++);
            if (c == '"') {
                return sb.toString();
            }
            if (c == '\\') {
                if (i >= s.length()) {
                    break;
                }
                char e = s.charAt(i++);
                switch (e) {
                    case '"', '\\', '/' -> sb.append(e);
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'u' -> {
                        if (i + 4 > s.length()) {
                            throw new IllegalArgumentException("escape unicode incompleto");
                        }
                        int cp = Integer.parseInt(s.substring(i, i + 4), 16);
                        sb.append((char) cp);
                        i += 4;
                    }
                    default -> throw new IllegalArgumentException("escape inválido");
                }
            } else {
                sb.append(c);
            }
        }
        throw new IllegalArgumentException("string não terminada");
    }

    private Object readNumber() {
        int inicio = i;
        if (peek('-')) {
            i++;
        }
        while (i < s.length()) {
            char c = s.charAt(i);
            if (!Character.isDigit(c) && c != '.') {
                break;
            }
            i++;
        }
        String numero = s.substring(inicio, i);
        if (numero.contains(".")) {
            return Double.parseDouble(numero);
        }
        return Long.parseLong(numero);
    }

    private Boolean readBool() {
        if (s.startsWith("true", i)) {
            i += 4;
            return true;
        }
        if (s.startsWith("false", i)) {
            i += 5;
            return false;
        }
        throw new IllegalArgumentException("booleano inválido");
    }

    private Object readNull() {
        if (s.startsWith("null", i)) {
            i += 4;
            return null;
        }
        throw new IllegalArgumentException("null inválido");
    }

    private void skip() {
        while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
            i++;
        }
    }

    private boolean peek(char c) {
        return i < s.length() && s.charAt(i) == c;
    }

    private void expect(char c) {
        skip();
        if (i >= s.length() || s.charAt(i) != c) {
            throw new IllegalArgumentException("esperado '" + c + "'");
        }
        i++;
    }
}
