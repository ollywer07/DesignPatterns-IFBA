package abstractfactory;

import builder.CBuilder;
import builder.IBuilder;
import factory.IFactory;
import highlight.SyntaxHighlighter;

/** Nova instância a cada criação, como no Abstract Factory original. */
public class CFactory implements IFactory {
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
