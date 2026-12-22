package builder;

/** Espelha AbstractFactory/src/JavaBuilder.java e Singleton/src/JavaBuilder.java. */
public class JavaBuilder implements IBuilder {
    @Override
    public String mensagem() {
        return "Compilando arquivo .java";
    }

    @Override
    public String comando(String arquivo) {
        return "javac " + arquivo;
    }
}
