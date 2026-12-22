package linguagens

import (
	"fmt"
	"sync/atomic"

	"designpatterns/highlight"
)

// Builder é o mesmo papel de IBuilder.java.
type Builder interface {
	Mensagem() string
	Comando(arquivo string) string
}

// Factory é o mesmo papel de IFactory.java.
type Factory interface {
	SuportedExtension() string
	CreateBuilder() Builder
	CreateSyntaxHighlighter(text string) string
	InstanceID() string
	Nome() string
}

type javaBuilder struct{}

func (javaBuilder) Mensagem() string { return "Compilando arquivo .java" }
func (javaBuilder) Comando(arquivo string) string {
	return "javac " + arquivo
}

type cBuilder struct{}

func (cBuilder) Mensagem() string { return "Compilando arquivo .cpp" }
func (cBuilder) Comando(arquivo string) string {
	return "gcc -o arquivo " + arquivo
}

var seq atomic.Uint64

// JavaFactory cria builder e highlighter de Java. Cada NewJavaFactory é outro objeto.
type JavaFactory struct {
	id string
}

func NewJavaFactory() *JavaFactory {
	return &JavaFactory{id: fmt.Sprintf("JavaFactory@%d", seq.Add(1))}
}

func (f *JavaFactory) SuportedExtension() string { return "java" }
func (f *JavaFactory) CreateBuilder() Builder    { return javaBuilder{} }
func (f *JavaFactory) CreateSyntaxHighlighter(text string) string {
	return highlight.ToHTML("java", text)
}
func (f *JavaFactory) InstanceID() string { return f.id }
func (f *JavaFactory) Nome() string       { return "JavaFactory" }

// CFactory cria builder e highlighter de C++. Cada NewCFactory é outro objeto.
type CFactory struct {
	id string
}

func NewCFactory() *CFactory {
	return &CFactory{id: fmt.Sprintf("CFactory@%d", seq.Add(1))}
}

func (f *CFactory) SuportedExtension() string { return "cpp" }
func (f *CFactory) CreateBuilder() Builder    { return cBuilder{} }
func (f *CFactory) CreateSyntaxHighlighter(text string) string {
	return highlight.ToHTML("cpp", text)
}
func (f *CFactory) InstanceID() string { return f.id }
func (f *CFactory) Nome() string       { return "CFactory" }

func Arquivo(extensao string) string {
	if extensao == "cpp" {
		return "Main.cpp"
	}
	return "ArquivoHighlighter.java"
}

func CodigoPadrao(linguagem string) string {
	if linguagem == "cpp" {
		return "#include<stdio.h>\n\nint main () {\n\n\tprintf(\"Hello World C++\");\n}\n"
	}
	return "public class ArquivoHighlighter {\n\n\tpublic static void main(String[] args) {\n\t\tSystem.out.println(\"Hello World Java\");\n\n\t}\n\n}\n"
}
