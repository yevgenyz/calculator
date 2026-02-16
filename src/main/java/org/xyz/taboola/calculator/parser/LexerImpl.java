package org.xyz.taboola.calculator.parser;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Lexical analyzer that converts input text into tokens.
 * Handles numbers, identifiers, operators, and delimiters.
 */
final class LexerImpl implements Lexer {
    private String input;
    private int position = 0;

    @Override
    public List<Token> tokenize(String input) {
        this.input = Optional.ofNullable(input).orElse("");
        List<Token> tokens = new ArrayList<>();

        while (position < this.input.length()) {
            char current = this.input.charAt(position);

            // Skip whitespace
            if (Character.isWhitespace(current)) {
                position++;
                continue;
            }

            // Numbers
            if (Character.isDigit(current)) {
                tokens.add(readNumber());
                continue;
            }

            // Identifiers
            if (Character.isLetter(current) || current == '_') {
                tokens.add(readIdentifier());
                continue;
            }

            // Two-character operators
            if (position + 1 < this.input.length()) {
                String twoChar = this.input.substring(position, position + 2);
                Token.TokenType type = switch (twoChar) {
                    case "++" -> Token.TokenType.INCREMENT;
                    case "--" -> Token.TokenType.DECREMENT;
                    case "+=" -> Token.TokenType.PLUS_ASSIGN;
                    case "-=" -> Token.TokenType.MINUS_ASSIGN;
                    case "*=" -> Token.TokenType.MULTIPLY_ASSIGN;
                    case "/=" -> Token.TokenType.DIVIDE_ASSIGN;
                    default -> null;
                };

                if (type != null) {
                    tokens.add(new Token(type, twoChar, position));
                    position += 2;
                    continue;
                }
            }

            // Single-character operators and delimiters
            Token.TokenType type = switch (current) {
                case '+' -> Token.TokenType.PLUS;
                case '-' -> Token.TokenType.MINUS;
                case '*' -> Token.TokenType.MULTIPLY;
                case '/' -> Token.TokenType.DIVIDE;
                case '=' -> Token.TokenType.ASSIGN;
                case '(' -> Token.TokenType.LEFT_PARENTHESIS;
                case ')' -> Token.TokenType.RIGHT_PARENTHESIS;
                default -> null;
            };

            if (type != null) {
                tokens.add(new Token(type, String.valueOf(current), position));
                position++;
                continue;
            }

            throw new ParseException("Unexpected character: '" + current + "' at position " + position);
        }

        tokens.add(new Token(Token.TokenType.EOF, "", position));
        return tokens;
    }

    private Token readNumber() {
        int start = position;
        while (position < input.length() && Character.isDigit(input.charAt(position))) {
            position++;
        }
        String value = input.substring(start, position);
        return new Token(Token.TokenType.NUMBER, value, start);
    }

    private Token readIdentifier() {
        int start = position;
        while (position < input.length()) {
            char c = input.charAt(position);
            if (Character.isLetterOrDigit(c) || c == '_') {
                position++;
            } else {
                break;
            }
        }
        String value = input.substring(start, position);
        return new Token(Token.TokenType.IDENTIFIER, value, start);
    }
}
