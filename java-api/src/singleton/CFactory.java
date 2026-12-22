package singleton;

import builder.CBuilder;
import builder.IBuilder;
import factory.IFactory;
import highlight.SyntaxHighlighter;

/** Espelha Singleton/src/CFactory.java: construtor privado e getInstance(). */
public class CFactory implements IFactory {
    private static CFactory instance;

    private CFactory() {}

    public static synchronized CFactory getInstance() {
        if (instance == null) {
            instance = new CFactory();
        }
        return instance;
    }

    @Override
    public String suportedExtension() {
        return "cpp";
    }

    @Override
    public IBuilder createBuilder() {
        return new CBuilder();
    }

    @Override
    public String createSyntaxHighlighter(String text) {
        return SyntaxHighlighter.toHtml("cpp", text);
    }

    @Override
    public String instanceId() {
        return nome() + "@" + Integer.toHexString(System.identityHashCode(this));
    }

    @Override
    public String nome() {
        return "CFactory";
    }
}
