package org.xyz.taboola.calculator.parser;

class StateMachineParserTest extends ParserTest {
    @Override
    protected Parser createParser(Lexer lexer) {
        return new StateMachineParser(lexer);
    }
}
