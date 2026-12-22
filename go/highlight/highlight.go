package highlight

import (
	"html"
	"strings"
	"unicode"
)

var javaKeywords = set(
	"abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class",
	"const", "continue", "default", "do", "double", "else", "enum", "extends", "final",
	"finally", "float", "for", "goto", "if", "implements", "import", "instanceof", "int",
	"interface", "long", "native", "new", "package", "private", "protected", "public",
	"return", "short", "static", "strictfp", "super", "switch", "synchronized", "this",
	"throw", "throws", "transient", "try", "void", "volatile", "while", "true", "false", "null",
	"var", "record",
)

var cKeywords = set(
	"auto", "break", "case", "char", "const", "continue", "default", "do", "double", "else",
	"enum", "extern", "float", "for", "goto", "if", "inline", "int", "long", "register",
	"restrict", "return", "short", "signed", "sizeof", "static", "struct", "switch",
	"typedef", "union", "unsigned", "void", "volatile", "while",
)

// ToHTML colore o código do exemplo, no papel do JavaSyntaxHighlighter e do CSyntaxHighlighter.
func ToHTML(linguagem, source string) string {
	if source == "" {
		return ""
	}
	palavras := javaKeywords
	cpp := linguagem == "cpp" || linguagem == "c"
	if cpp {
		palavras = cKeywords
	}
	runes := []rune(source)
	var htmlOut strings.Builder
	i := 0
	n := len(runes)
	for i < n {
		c := runes[i]
		if c == '/' && i+1 < n && runes[i+1] == '/' {
			j := i
			for j < n && runes[j] != '\n' {
				j++
			}
			htmlOut.WriteString(span("tok-cmt", string(runes[i:j])))
			i = j
			continue
		}
		if c == '/' && i+1 < n && runes[i+1] == '*' {
			j := i + 2
			for j+1 < n && !(runes[j] == '*' && runes[j+1] == '/') {
				j++
			}
			if j+1 < n {
				j += 2
			} else {
				j = n
			}
			htmlOut.WriteString(span("tok-cmt", string(runes[i:j])))
			i = j
			continue
		}
		if c == '"' || c == '\'' {
			aspa := c
			j := i + 1
			for j < n && runes[j] != aspa && runes[j] != '\n' {
				if runes[j] == '\\' && j+1 < n {
					j += 2
				} else {
					j++
				}
			}
			if j < n && runes[j] == aspa {
				j++
			}
			htmlOut.WriteString(span("tok-str", string(runes[i:j])))
			i = j
			continue
		}
		if cpp && c == '#' {
			j := i
			for j < n && runes[j] != '\n' {
				j++
			}
			htmlOut.WriteString(span("tok-pre", string(runes[i:j])))
			i = j
			continue
		}
		if unicode.IsLetter(c) || c == '_' {
			j := i + 1
			for j < n && (unicode.IsLetter(runes[j]) || unicode.IsDigit(runes[j]) || runes[j] == '_') {
				j++
			}
			palavra := string(runes[i:j])
			if _, ok := palavras[palavra]; ok {
				htmlOut.WriteString(span("tok-kw", palavra))
			} else {
				htmlOut.WriteString(html.EscapeString(palavra))
			}
			i = j
			continue
		}
		htmlOut.WriteString(html.EscapeString(string(c)))
		i++
	}
	return htmlOut.String()
}

func span(class, text string) string {
	return `<span class="` + class + `">` + html.EscapeString(text) + `</span>`
}

func set(words ...string) map[string]struct{} {
	m := make(map[string]struct{}, len(words))
	for _, w := range words {
		m[w] = struct{}{}
	}
	return m
}
