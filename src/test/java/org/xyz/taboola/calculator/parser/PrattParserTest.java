package org.xyz.taboola.calculator.parser;

public class PrattParserTest extends ParserTest {
    @Override
    protected Parser createParser(Lexer lexer) {
        return new PrattParser(lexer);
    }
}
