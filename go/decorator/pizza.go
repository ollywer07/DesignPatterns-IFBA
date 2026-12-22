package decorator

import "strings"

// Pizza é o mesmo contrato de interfaces/PizzaComponent.java.
type Pizza interface {
	Preparar() []string
}

// PizzaSimples espelha Decorator/src/PizzaSimples.java.
type PizzaSimples struct{}

func (PizzaSimples) Preparar() []string {
	return []string{"Preparando massa + molho + queijo"}
}

// PresuntoDecorator espelha Decorator/src/PresuntoDecorator.java.
type PresuntoDecorator struct {
	Decorated Pizza
}

func (d PresuntoDecorator) Preparar() []string {
	return append(d.Decorated.Preparar(), "Colocando a presunto")
}

// Montar repete o embrulho do exemplo: massa simples, com zero ou mais presuntos.
func Montar(camadas int) (estrutura, saida string, passos []string) {
	if camadas < 0 {
		camadas = 0
	}
	if camadas > 8 {
		camadas = 8
	}
	var pizza Pizza = PizzaSimples{}
	estrutura = "PizzaSimples"
	for i := 0; i < camadas; i++ {
		pizza = PresuntoDecorator{Decorated: pizza}
		estrutura = "PresuntoDecorator(" + estrutura + ")"
	}
	passos = pizza.Preparar()
	saida = strings.Join(passos, "\n") + "\n"
	return estrutura, saida, passos
}
