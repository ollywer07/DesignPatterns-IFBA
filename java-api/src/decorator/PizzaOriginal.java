package decorator;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Chama as classes originais do pacote Decorator (PizzaSimples e PresuntoDecorator).
 * Elas estão no pacote default, então a ligação é por reflexão, e a saída de
 * System.out.println é capturada para a API.
 */
public final class PizzaOriginal {
    private PizzaOriginal() {}

    public record Resultado(int camadas, String estrutura, String saida, List<String> passos) {}

    public static Resultado preparar(int camadas) throws Exception {
        if (camadas < 0) {
            camadas = 0;
        }
        if (camadas > 8) {
            camadas = 8;
        }

        synchronized (PizzaOriginal.class) {
            PrintStream anterior = System.out;
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            PrintStream captura = new PrintStream(buffer, true, StandardCharsets.UTF_8);
            System.setOut(captura);
            try {
                Class<?> componente = Class.forName("interfaces.PizzaComponent");
                Class<?> simples = Class.forName("PizzaSimples");
                Class<?> presunto = Class.forName("PresuntoDecorator");
                Constructor<?> embrulho = presunto.getConstructor(componente);

                Object pizza = simples.getDeclaredConstructor().newInstance();
                String estrutura = "PizzaSimples";
                for (int i = 0; i < camadas; i++) {
                    pizza = embrulho.newInstance(pizza);
                    estrutura = "PresuntoDecorator(" + estrutura + ")";
                }

                Method preparar = pizza.getClass().getMethod("preparar");
                preparar.invoke(pizza);
                captura.flush();

                String saida = buffer.toString(StandardCharsets.UTF_8);
                List<String> passos = new ArrayList<>();
                for (String linha : saida.split("\\R")) {
                    if (!linha.isBlank()) {
                        passos.add(linha);
                    }
                }
                return new Resultado(camadas, estrutura, saida, passos);
            } finally {
                System.setOut(anterior);
            }
        }
    }
}
