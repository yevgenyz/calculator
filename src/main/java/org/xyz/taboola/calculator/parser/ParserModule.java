package org.xyz.taboola.calculator.parser;

import com.google.inject.AbstractModule;

public class ParserModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(Lexer.class).to(LexerImpl.class);
        bind(Parser.class).to(ParserImpl.class);
    }
}
