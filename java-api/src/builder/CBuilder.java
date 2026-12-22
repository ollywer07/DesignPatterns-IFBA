package builder;

/** Espelha AbstractFactory/src/CBuilder.java e Singleton/src/CBuilder.java. */
public class CBuilder implements IBuilder {
    @Override
    public String mensagem() {
        return "Compilando arquivo .cpp";
    }

    @Override
    public String comando(String arquivo) {
        return "gcc -o arquivo " + arquivo;
    }
}
