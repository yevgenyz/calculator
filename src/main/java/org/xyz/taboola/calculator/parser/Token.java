package org.xyz.taboola.calculator.parser;

import org.jetbrains.annotations.NotNull;

/**
 * Represents a token from the lexical analysis phase.
 */
public record Token(TokenType type, String value, int position) {

    public enum TokenType {
        // Literals and identifiers
        NUMBER,
        IDENTIFIER,

        // Operators
        PLUS,             // +
        MINUS,            // -
        MULTIPLY,         // *
        DIVIDE,           // /

        // Increment/Decrement
        INCREMENT,        // ++
        DECREMENT,        // --

        // Assignment
        ASSIGN,           // =
        PLUS_ASSIGN,      // +=
        MINUS_ASSIGN,     // -=
        MULTIPLY_ASSIGN,  // *=
        DIVIDE_ASSIGN,    // /=

        // Delimiters
        LEFT_PARENTHESIS, // (
        RIGHT_PARENTHESIS,// )

        // Special
        EOF,
        NEWLINE
    }

    @NotNull
    @Override
    public String toString() {
        return String.format("Token(%s, '%s', pos=%d)", type, value, position);
    }
}
