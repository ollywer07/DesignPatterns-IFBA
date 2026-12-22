package abstractfactory;

import builder.IBuilder;
import builder.JavaBuilder;
import factory.IFactory;
import highlight.SyntaxHighlighter;

/** Nova instância a cada criação, como no Abstract Factory original. */
public class JavaFactory implements IFactory {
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
