package org.xyz.taboola.calculator.parser;

import java.util.List;

public interface Lexer {
    List<Token> tokenize(String input);
}
