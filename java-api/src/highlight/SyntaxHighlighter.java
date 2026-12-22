package highlight;

import java.util.Set;

/** Destaque simples, no lugar da janela Swing (RSyntaxTextArea) dos exemplos originais. */
public final class SyntaxHighlighter {
    private static final Set<String> JAVA = Set.of(
            "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class",
            "const", "continue", "default", "do", "double", "else", "enum", "extends", "final",
            "finally", "float", "for", "goto", "if", "implements", "import", "instanceof", "int",
            "interface", "long", "native", "new", "package", "private", "protected", "public",
            "return", "short", "static", "strictfp", "super", "switch", "synchronized", "this",
            "throw", "throws", "transient", "try", "void", "volatile", "while", "true", "false", "null",
            "var", "record");

    private static final Set<String> C = Set.of(
            "auto", "break", "case", "char", "const", "continue", "default", "do", "double", "else",
            "enum", "extern", "float", "for", "goto", "if", "inline", "int", "long", "register",
            "restrict", "return", "short", "signed", "sizeof", "static", "struct", "switch",
            "typedef", "union", "unsigned", "void", "volatile", "while");

    private SyntaxHighlighter() {}

    public static String toHtml(String linguagem, String texto) {
        if (texto == null || texto.isEmpty()) {
            return "";
        }
        Set<String> palavras = "cpp".equals(linguagem) || "c".equals(linguagem) ? C : JAVA;
        boolean cpp = palavras == C;
        StringBuilder html = new StringBuilder(texto.length() * 2);
        int i = 0;
        int n = texto.length();
        while (i < n) {
            char c = texto.charAt(i);
            if (c == '/' && i + 1 < n && texto.charAt(i + 1) == '/') {
                int j = i;
                while (j < n && texto.charAt(j) != '\n') {
                    j++;
                }
                html.append(span("tok-cmt", texto.substring(i, j)));
                i = j;
                continue;
            }
            if (c == '/' && i + 1 < n && texto.charAt(i + 1) == '*') {
                int j = i + 2;
                while (j + 1 < n && !(texto.charAt(j) == '*' && texto.charAt(j + 1) == '/')) {
                    j++;
                }
                j = Math.min(n, j + 2);
                html.append(span("tok-cmt", texto.substring(i, j)));
                i = j;
                continue;
            }
            if (c == '"' || c == '\'') {
                char aspa = c;
                int j = i + 1;
                while (j < n && texto.charAt(j) != aspa && texto.charAt(j) != '\n') {
                    if (texto.charAt(j) == '\\' && j + 1 < n) {
                        j += 2;
                    } else {
                        j++;
                    }
                }
                if (j < n && texto.charAt(j) == aspa) {
                    j++;
                }
                html.append(span("tok-str", texto.substring(i, j)));
                i = j;
                continue;
            }
            if (cpp && c == '#') {
                int j = i;
                while (j < n && texto.charAt(j) != '\n') {
                    j++;
                }
                html.append(span("tok-pre", texto.substring(i, j)));
                i = j;
                continue;
            }
            if (Character.isLetter(c) || c == '_') {
                int j = i + 1;
                while (j < n) {
                    char d = texto.charAt(j);
                    if (!Character.isLetterOrDigit(d) && d != '_') {
                        break;
                    }
                    j++;
                }
                String palavra = texto.substring(i, j);
                if (palavras.contains(palavra)) {
                    html.append(span("tok-kw", palavra));
                } else {
                    html.append(escapar(palavra));
                }
                i = j;
                continue;
            }
            html.append(escapar(String.valueOf(c)));
            i++;
        }
        return html.toString();
    }

    private static String span(String classe, String texto) {
        return "<span class=\"" + classe + "\">" + escapar(texto) + "</span>";
    }

    private static String escapar(String texto) {
        StringBuilder sb = new StringBuilder(texto.length());
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            switch (c) {
                case '&' -> sb.append("&amp;");
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }
}
