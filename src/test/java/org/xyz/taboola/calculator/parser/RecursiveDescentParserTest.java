package org.xyz.taboola.calculator.parser;

public class RecursiveDescentParserTest extends ParserTest {
    @Override
    protected Parser createParser(Lexer lexer) {
        return new RecursiveDescentParser(lexer);
    }
}
