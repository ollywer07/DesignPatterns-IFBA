package main

import (
	"encoding/json"
	"errors"
	"io"
	"log"
	"net/http"
	"os"
	"strings"

	"designpatterns/decorator"
	"designpatterns/linguagens"
	"designpatterns/singleton"
)

const porta = "8081"

func main() {
	mux := http.NewServeMux()
	mux.HandleFunc("/api/health", withCORS(health))
	mux.HandleFunc("/api/decorator", withCORS(pizza))
	mux.HandleFunc("/api/abstract-factory", withCORS(func(w http.ResponseWriter, r *http.Request) {
		fabrica(w, r, false)
	}))
	mux.HandleFunc("/api/singleton", withCORS(func(w http.ResponseWriter, r *http.Request) {
		fabrica(w, r, true)
	}))
	mux.Handle("/", http.FileServer(http.Dir(pastaWeb())))

	log.Printf("API Go em http://localhost:%s", porta)
	log.Fatal(http.ListenAndServe(":"+porta, mux))
}

func health(w http.ResponseWriter, r *http.Request) {
	if r.Method != http.MethodGet {
		erro(w, http.StatusMethodNotAllowed, "use GET")
		return
	}
	escrever(w, http.StatusOK, map[string]string{"runtime": "go", "status": "ok"})
}

func pizza(w http.ResponseWriter, r *http.Request) {
	if r.Method != http.MethodPost {
		erro(w, http.StatusMethodNotAllowed, "use POST")
		return
	}
	var pedido struct {
		Camadas *int `json:"camadas"`
	}
	if err := lerJSON(r, &pedido); err != nil {
		erro(w, http.StatusBadRequest, err.Error())
		return
	}
	camadas := 1
	if pedido.Camadas != nil {
		camadas = *pedido.Camadas
	}
	estrutura, saida, passos := decorator.Montar(camadas)
	usadas := 0
	if len(passos) > 1 {
		usadas = len(passos) - 1
	}
	escrever(w, http.StatusOK, map[string]any{
		"runtime":   "go",
		"padrao":    "Decorator",
		"fonte":     "go/decorator/pizza.go",
		"camadas":   usadas,
		"estrutura": estrutura,
		"saida":     saida,
		"passos":    passos,
	})
}

type pedidoFabrica struct {
	Linguagem string `json:"linguagem"`
	Codigo    string `json:"codigo"`
}

func fabrica(w http.ResponseWriter, r *http.Request, usarSingleton bool) {
	if r.Method != http.MethodPost {
		erro(w, http.StatusMethodNotAllowed, "use POST")
		return
	}
	var pedido pedidoFabrica
	if err := lerJSON(r, &pedido); err != nil {
		erro(w, http.StatusBadRequest, err.Error())
		return
	}
	linguagem, ok := normalizar(pedido.Linguagem)
	if !ok {
		erro(w, http.StatusBadRequest, "linguagem deve ser java ou cpp")
		return
	}
	if len(pedido.Codigo) > 20_000 {
		erro(w, http.StatusBadRequest, "código grande demais")
		return
	}
	codigo := pedido.Codigo
	if strings.TrimSpace(codigo) == "" {
		codigo = linguagens.CodigoPadrao(linguagem)
	}

	primeira, segunda := par(linguagem, usarSingleton)
	builder := primeira.CreateBuilder()
	padrao := "Abstract Factory"
	fonte := "go/linguagens/factory.go"
	if usarSingleton {
		padrao = "Singleton"
		fonte = "go/singleton/singleton.go"
	}
	escrever(w, http.StatusOK, map[string]any{
		"runtime":          "go",
		"padrao":           padrao,
		"fonte":            fonte,
		"linguagem":        linguagem,
		"fabrica":          primeira.Nome(),
		"extensao":         primeira.SuportedExtension(),
		"instancia":        primeira.InstanceID(),
		"segundaInstancia": segunda.InstanceID(),
		"mesmaInstancia":   primeira.InstanceID() == segunda.InstanceID(),
		"compilacao":       builder.Mensagem(),
		"comando":          builder.Comando(linguagens.Arquivo(primeira.SuportedExtension())),
		"executado":        false,
		"destaqueHtml":     primeira.CreateSyntaxHighlighter(codigo),
	})
}

func par(linguagem string, usarSingleton bool) (linguagens.Factory, linguagens.Factory) {
	if usarSingleton {
		if linguagem == "cpp" {
			return singleton.C(), singleton.C()
		}
		return singleton.Java(), singleton.Java()
	}
	if linguagem == "cpp" {
		return linguagens.NewCFactory(), linguagens.NewCFactory()
	}
	return linguagens.NewJavaFactory(), linguagens.NewJavaFactory()
}

func normalizar(linguagem string) (string, bool) {
	switch strings.ToLower(strings.TrimSpace(linguagem)) {
	case "", "java":
		return "java", true
	case "c", "cpp", "c++":
		return "cpp", true
	default:
		return "", false
	}
}

func lerJSON(r *http.Request, destino any) error {
	defer r.Body.Close()
	corpo, err := io.ReadAll(io.LimitReader(r.Body, 100_001))
	if err != nil {
		return err
	}
	if len(corpo) > 100_000 {
		return errors.New("corpo grande demais")
	}
	if len(strings.TrimSpace(string(corpo))) == 0 {
		return nil
	}
	if err := json.Unmarshal(corpo, destino); err != nil {
		return errors.New("JSON inválido")
	}
	return nil
}

func escrever(w http.ResponseWriter, status int, payload any) {
	w.Header().Set("Content-Type", "application/json; charset=utf-8")
	w.WriteHeader(status)
	enc := json.NewEncoder(w)
	enc.SetEscapeHTML(false)
	_ = enc.Encode(payload)
}

func erro(w http.ResponseWriter, status int, mensagem string) {
	escrever(w, status, map[string]string{"erro": mensagem})
}

func withCORS(next http.HandlerFunc) http.HandlerFunc {
	return func(w http.ResponseWriter, r *http.Request) {
		w.Header().Set("Access-Control-Allow-Origin", "*")
		w.Header().Set("Access-Control-Allow-Methods", "GET, POST, OPTIONS")
		w.Header().Set("Access-Control-Allow-Headers", "Content-Type")
		if r.Method == http.MethodOptions {
			w.WriteHeader(http.StatusNoContent)
			return
		}
		next(w, r)
	}
}

func pastaWeb() string {
	for _, candidata := range []string{"../web", "web"} {
		info, err := os.Stat(candidata)
		if err == nil && info.IsDir() {
			return candidata
		}
	}
	return "../web"
}
