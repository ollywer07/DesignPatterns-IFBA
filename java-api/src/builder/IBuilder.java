package builder;

/** Mesmo papel de IBuilder nos exemplos Abstract Factory e Singleton. */
public interface IBuilder {
    String mensagem();

    String comando(String arquivo);
}
