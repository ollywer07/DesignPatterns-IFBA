package factory;

import builder.IBuilder;

/**
 * Mesmos métodos dos exemplos originais (suportedExtension, createBuilder,
 * createSyntaxHighlither). O highlighter devolve HTML em vez de um JFrame.
 */
public interface IFactory {
    String suportedExtension();

    IBuilder createBuilder();

    String createSyntaxHighlighter(String text);

    String instanceId();

    String nome();
}
