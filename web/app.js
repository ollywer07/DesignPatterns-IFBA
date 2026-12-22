const ROTAS = {
  java: "http://localhost:8080",
  go: "http://localhost:8081",
};

const EXEMPLO_JAVA = `public class ArquivoHighlighter {

	public static void main(String[] args) {
		System.out.println("Hello World Java");

	}

}
`;

const EXEMPLO_CPP = `#include<stdio.h>

int main () {

	printf("Hello World C++");
}
`;

const amostras = new Set([EXEMPLO_JAVA, EXEMPLO_CPP, ""]);

document.querySelector("#codigo").value = EXEMPLO_JAVA;
document.querySelector("#codigo-singleton").value = EXEMPLO_JAVA;

document.querySelector("#comparar").addEventListener("change", (evento) => {
  document.querySelectorAll("input[name=runtime]").forEach((campo) => {
    campo.disabled = evento.target.checked;
  });
});

ligarAmostra("#linguagem", "#codigo");
ligarAmostra("#linguagem-singleton", "#codigo-singleton");

document.querySelector("#form-decorator").addEventListener("submit", async (evento) => {
  evento.preventDefault();
  const camadas = Number(document.querySelector("#camadas").value);
  await executar(evento.submitter, "#resultado-decorator", "/api/decorator", { camadas }, desenharPizza);
});

document.querySelector("#form-factory").addEventListener("submit", async (evento) => {
  evento.preventDefault();
  await executar(evento.submitter, "#resultado-factory", "/api/abstract-factory", corpoCodigo("#linguagem", "#codigo"), desenharFabrica);
});

document.querySelector("#form-singleton").addEventListener("submit", async (evento) => {
  evento.preventDefault();
  await executar(evento.submitter, "#resultado-singleton", "/api/singleton", corpoCodigo("#linguagem-singleton", "#codigo-singleton"), desenharFabrica);
});

verificarServidores();

function ligarAmostra(seletorLinguagem, seletorCodigo) {
  const linguagem = document.querySelector(seletorLinguagem);
  const codigo = document.querySelector(seletorCodigo);
  linguagem.addEventListener("change", () => {
    if (amostras.has(codigo.value)) {
      codigo.value = linguagem.value === "cpp" ? EXEMPLO_CPP : EXEMPLO_JAVA;
    }
  });
}

function corpoCodigo(seletorLinguagem, seletorCodigo) {
  return {
    linguagem: document.querySelector(seletorLinguagem).value,
    codigo: document.querySelector(seletorCodigo).value,
  };
}

function runtimesEscolhidos() {
  if (document.querySelector("#comparar").checked) {
    return ["java", "go"];
  }
  return [document.querySelector("input[name=runtime]:checked").value];
}

async function executar(botao, seletor, caminho, corpo, desenhar) {
  const destino = document.querySelector(seletor);
  botao.disabled = true;
  destino.innerHTML = "";
  destino.classList.remove("comparando");
  try {
    const alvos = runtimesEscolhidos();
    if (alvos.length > 1) {
      destino.classList.add("comparando");
    }
    const respostas = await Promise.all(alvos.map((runtime) => postar(runtime, caminho, corpo)));
    respostas.forEach((resposta) => destino.append(desenhar(resposta)));
  } finally {
    botao.disabled = false;
  }
}

async function postar(runtime, caminho, corpo) {
  try {
    const resp = await fetch(ROTAS[runtime] + caminho, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(corpo),
    });
    const data = await resp.json();
    if (!resp.ok) {
      throw new Error(data.erro || "a API respondeu " + resp.status);
    }
    return { runtime, data };
  } catch (erro) {
    const mensagem = erro instanceof TypeError
      ? "sem resposta em " + ROTAS[runtime]
      : erro.message;
    return { runtime, erro: mensagem };
  }
}

function desenharPizza(resposta) {
  const painel = base(resposta);
  if (resposta.erro) {
    return painel;
  }
  const data = resposta.data;
  const titulo = document.createElement("strong");
  titulo.textContent = data.estrutura;
  painel.append(titulo);

  let caixa = null;
  const raiz = document.createElement("div");
  for (let i = 0; i < data.camadas; i++) {
    const camada = document.createElement("div");
    camada.className = "ninho";
    camada.append(document.createTextNode("PresuntoDecorator"));
    if (caixa) {
      caixa.append(camada);
    } else {
      raiz.append(camada);
    }
    caixa = camada;
  }
  const massa = document.createElement("div");
  massa.className = "ninho";
  massa.textContent = "PizzaSimples";
  if (caixa) {
    caixa.append(massa);
  } else {
    raiz.append(massa);
  }
  painel.append(raiz);

  const consoleSaida = document.createElement("pre");
  consoleSaida.className = "console";
  consoleSaida.textContent = data.saida;
  painel.append(consoleSaida);
  painel.append(fonte(data.fonte));
  return painel;
}

function desenharFabrica(resposta) {
  const painel = base(resposta);
  if (resposta.erro) {
    return painel;
  }
  const data = resposta.data;
  const esperaMesma = data.padrao === "Singleton";
  const ids = document.createElement("div");
  ids.className = "ids";
  ids.innerHTML = "<div>1ª <code></code></div><div>2ª <code></code></div>";
  ids.querySelectorAll("code")[0].textContent = data.instancia;
  ids.querySelectorAll("code")[1].textContent = data.segundaInstancia;
  painel.append(ids);

  const aviso = document.createElement("p");
  aviso.className = "aviso";
  const bateu = data.mesmaInstancia === esperaMesma;
  if (esperaMesma) {
    aviso.textContent = bateu
      ? "getInstance devolveu o mesmo objeto."
      : "As duas chamadas devolveram objetos diferentes.";
  } else {
    aviso.textContent = bateu
      ? "Cada criação gerou outra fábrica."
      : "As duas criações devolveram o mesmo objeto.";
  }
  painel.append(aviso);

  const compilacao = document.createElement("p");
  compilacao.className = "aviso";
  compilacao.textContent = data.compilacao + " — " + data.comando;
  painel.append(compilacao);

  const codigo = document.createElement("pre");
  codigo.className = "codigo";
  codigo.innerHTML = data.destaqueHtml;
  painel.append(codigo);
  painel.append(fonte(data.fonte));
  return painel;
}

function base(resposta) {
  const painel = document.createElement("section");
  painel.className = "painel" + (resposta.erro ? " erro" : "");
  const selo = document.createElement("span");
  selo.className = "runtime " + resposta.runtime;
  selo.textContent = resposta.runtime === "java" ? "Java" : "Go";
  painel.append(selo);
  if (resposta.erro) {
    const texto = document.createElement("p");
    texto.textContent = resposta.erro;
    painel.append(texto);
  }
  return painel;
}

function fonte(caminho) {
  const el = document.createElement("p");
  el.className = "meta";
  el.textContent = caminho;
  return el;
}

async function verificarServidores() {
  await Promise.all(Object.keys(ROTAS).map(async (runtime) => {
    const el = document.querySelector("#status-" + runtime);
    try {
      const resp = await fetch(ROTAS[runtime] + "/api/health");
      if (!resp.ok) {
        throw new Error("offline");
      }
      el.classList.add("online");
      el.textContent = (runtime === "java" ? "Java" : "Go") + " no ar";
    } catch {
      el.classList.add("offline");
      el.textContent = (runtime === "java" ? "Java" : "Go") + " offline";
    }
  }));
}
