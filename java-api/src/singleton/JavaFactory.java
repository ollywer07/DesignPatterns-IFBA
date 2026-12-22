package singleton;

import builder.IBuilder;
import builder.JavaBuilder;
import factory.IFactory;
import highlight.SyntaxHighlighter;

/** Espelha Singleton/src/JavaFactory.java: construtor privado e getInstance(). */
public class JavaFactory implements IFactory {
    private static JavaFactory instance;

    private JavaFactory() {}

    public static synchronized JavaFactory getInstance() {
        if (instance == null) {
            instance = new JavaFactory();
        }
        return instance;
    }

    @Override
    public String suportedExtension() {
        return "java";
    }

    @Override
    public IBuilder createBuilder() {
        return new JavaBuilder();
    }

    @Override
    public String createSyntaxHighlighter(String text) {
        return SyntaxHighlighter.toHtml("java", text);
    }

    @Override
    public String instanceId() {
        return nome() + "@" + Integer.toHexString(System.identityHashCode(this));
    }

    @Override
    public String nome() {
        return "JavaFactory";
    }
}
