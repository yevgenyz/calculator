package org.xyz.taboola.calculator.parser;

import java.util.List;

public interface Parser {
    List<Statement> parse(String input);
}
