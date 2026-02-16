package org.xyz.taboola.calculator.parser;

import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.List;

/**
 * Recursive descent parser for calculator expressions.
 * Handles operator precedence and supports both assignment and expression statements.
 */
final class RecursiveDescentParser implements Parser {
    private final Lexer lexer;

    private List<Token> tokens;
    private int position;

    @Inject
    public RecursiveDescentParser(Lexer lexer) {
        this.lexer = lexer;
    }

    @Override
    public List<Statement> parse(String input) {
        tokens = lexer.tokenize(input);
        position = 0;  // Explicit reset for clarity

        List<Statement> statements = new ArrayList<>();

        if (!isAtEnd()) {
            statements.add(parseStatement());
        }
        // Ensure we consumed everything - no trailing tokens allowed
        if (!isAtEnd() && current().type() != Token.TokenType.EOF) {
            throw new ParseException(
                    "Unexpected token after statement: %s at position %d".formatted(current(), current().position())
            );
        }

        return statements;
    }

    private Statement parseStatement() {
        // Check for assignment: IDENTIFIER (= | += | -= | *= | /=) expression
        if (current().type() == Token.TokenType.IDENTIFIER) {
            int savedPosition = position;
            Token identifier = advance();

            // Regular assignment
            if (match(Token.TokenType.ASSIGN)) {
                Expression expr = parseExpression();
                return new Statement.Assignment(identifier.value(), expr);
            }

            // Compound assignment (+=, -=, *=, /=)
            if (matchAny(Token.TokenType.PLUS_ASSIGN, Token.TokenType.MINUS_ASSIGN,
                    Token.TokenType.MULTIPLY_ASSIGN, Token.TokenType.DIVIDE_ASSIGN)) {
                Token.TokenType operatorType = previous().type();
                String op = extractOperator(operatorType);  // Clean mapping instead of substring
                Expression expr = parseExpression();
                return new Statement.Assignment(
                        identifier.value(),
                        new Expression.CompoundAssignment(identifier.value(), op, expr)
                );
            }

            // Not an assignment, backtrack and parse as expression statement
            position = savedPosition;
        }

        // Expression statement (e.g., ++i, i++, or just an expression)
        Expression expr = parseExpression();
        return new Statement.ExpressionStatement(expr);
    }

    private Expression parseExpression() {
        Expression left = parseMultiplyDivide();

        while (matchAny(Token.TokenType.PLUS, Token.TokenType.MINUS)) {
            String operator = previous().value();
            Expression right = parseMultiplyDivide();
            left = new Expression.BinaryOperation(left, operator, right);
        }

        return left;
    }

    private Expression parseMultiplyDivide() {
        Expression left = parseUnary();

        while (matchAny(Token.TokenType.MULTIPLY, Token.TokenType.DIVIDE)) {
            String operator = previous().value();
            Expression right = parseUnary();
            left = new Expression.BinaryOperation(left, operator, right);
        }

        return left;
    }

    private Expression parseUnary() {
        // Pre-increment: ++variable
        if (match(Token.TokenType.INCREMENT)) {
            Token variable = consume(Token.TokenType.IDENTIFIER, "Expected variable after ++");
            return new Expression.UnaryPrefix("++", variable.value());
        }

        // Pre-decrement: --variable
        if (match(Token.TokenType.DECREMENT)) {
            Token variable = consume(Token.TokenType.IDENTIFIER, "Expected variable after --");
            return new Expression.UnaryPrefix("--", variable.value());
        }

        return parsePrimary();
    }

    private Expression parsePrimary() {
        // Number literal
        if (match(Token.TokenType.NUMBER)) {
            return new Expression.NumberLiteral(Integer.parseInt(previous().value()));
        }

        // Variable or post-increment/decrement
        if (match(Token.TokenType.IDENTIFIER)) {
            String varName = previous().value();

            // Post-increment: variable++
            if (match(Token.TokenType.INCREMENT)) {
                return new Expression.UnaryPostfix(varName, "++");
            }

            // Post-decrement: variable--
            if (match(Token.TokenType.DECREMENT)) {
                return new Expression.UnaryPostfix(varName, "--");
            }

            return new Expression.Variable(varName);
        }

        // Parenthesized expression
        if (match(Token.TokenType.LEFT_PARENTHESIS)) {
            Expression expr = parseExpression();
            consume(Token.TokenType.RIGHT_PARENTHESIS, "Expected ')' after expression");
            return expr;
        }

        throw new ParseException("Unexpected token: " + current());
    }

    // Helper methods

    private boolean match(Token.TokenType type) {
        if (check(type)) {
            advance();
            return true;
        }
        return false;
    }

    private boolean matchAny(Token.TokenType... types) {
        for (Token.TokenType type : types) {
            if (match(type)) {
                return true;
            }
        }
        return false;
    }

    private boolean check(Token.TokenType type) {
        if (isAtEnd()) return false;
        return current().type() == type;
    }

    private Token advance() {
        if (!isAtEnd()) position++;
        return previous();
    }

    private boolean isAtEnd() {
        return position >= tokens.size() || current().type() == Token.TokenType.EOF;
    }

    private Token current() {
        if (position >= tokens.size()) {
            return tokens.getLast(); // Return EOF
        }
        return tokens.get(position);
    }

    private Token previous() {
        return tokens.get(position - 1);
    }

    private Token consume(Token.TokenType type, String errorMessage) {
        if (check(type)) return advance();
        throw new ParseException(errorMessage + " at position " + current().position());
    }

    /**
     * Extract the binary operator from a compound assignment token.
     * E.g., PLUS_ASSIGN -> "+"
     */
    private static String extractOperator(Token.TokenType type) {
        return switch (type) {
            case PLUS_ASSIGN -> "+";
            case MINUS_ASSIGN -> "-";
            case MULTIPLY_ASSIGN -> "*";
            case DIVIDE_ASSIGN -> "/";
            default -> throw new IllegalStateException("Not a compound assignment: " + type);
        };
    }
}
