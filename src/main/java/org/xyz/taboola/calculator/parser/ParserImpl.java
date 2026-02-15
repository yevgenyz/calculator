package org.xyz.taboola.calculator.parser;

import jakarta.inject.Inject;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Recursive descent parser for calculator expressions.
 * Handles operator precedence and supports both assignment and expression statements.
 */
final class ParserImpl implements Parser {
    private final Lexer lexer;

    private List<Token> tokens;
    private int position;

    @Inject
    public ParserImpl(Lexer lexer) {
        this.lexer = lexer;
        this.position = 0;
    }

    @Override
    public List<Statement> parse(String input) {
        List<Statement> statements = new ArrayList<>();

        tokens = lexer.tokenize(input);
        while (!isAtEnd()) {
            if (peek().type() == Token.TokenType.EOF) {
                break;
            }
            statements.add(parseStatement());

            if (!isAtEnd() && peek().type() != Token.TokenType.EOF) {
                throw new ParseException(
                        MessageFormat.format("Unexpected token after statement: {0} at position {1}",
                                peek(),
                                peek().position()
                        )
                );
            }
        }

        return statements;
    }

    private Statement parseStatement() {
        // Check for assignment: IDENTIFIER (= | += | -= | *= | /=) expression
        if (peek().type() == Token.TokenType.IDENTIFIER) {
            int savedPosition = position;
            Token identifier = advance();

            // Regular assignment
            if (match(Token.TokenType.ASSIGN)) {
                Expression expr = parseExpression();
                return new Statement.Assignment(identifier.value(), expr);
            }

            // Compound assignment
            if (matchAny(Token.TokenType.PLUS_ASSIGN, Token.TokenType.MINUS_ASSIGN,
                    Token.TokenType.MULTIPLY_ASSIGN, Token.TokenType.DIVIDE_ASSIGN)) {
                Token operator = previous();
                Expression expr = parseExpression();
                String op = operator.value().substring(0, 1); // Remove the '='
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
        return parseAddSubtract();
    }

    private Expression parseAddSubtract() {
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

        throw new ParseException("Unexpected token: " + peek());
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
        return peek().type() == type;
    }

    private Token advance() {
        if (!isAtEnd()) position++;
        return previous();
    }

    private boolean isAtEnd() {
        return position >= tokens.size() || peek().type() == Token.TokenType.EOF;
    }

    private Token peek() {
        if (position >= tokens.size()) {
            return tokens.getLast(); // Return EOF
        }
        return tokens.get(position);
    }

    private Token previous() {
        return tokens.get(position - 1);
    }

    private Token consume(Token.TokenType type, String message) {
        if (check(type)) return advance();
        throw new ParseException(message + " at position " + peek().position());
    }
}
