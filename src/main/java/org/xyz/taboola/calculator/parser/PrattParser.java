package org.xyz.taboola.calculator.parser;

import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Pratt Parser (Precedence Climbing) implementation.
 * <p>
 * Key advantages over recursive descent:
 * - Operator precedence handled naturally through numeric precedence values
 * - No separate method per precedence level
 * - Easy to add new operators - just add to precedence map
 * - More concise (~150 lines vs 200+)
 */
final class PrattParser implements Parser {

    // Operator precedence (higher number = higher precedence)
    private static final Map<Token.TokenType, Integer> PRECEDENCE = Map.of(
            Token.TokenType.ASSIGN, 1,
            Token.TokenType.PLUS_ASSIGN, 1,
            Token.TokenType.MINUS_ASSIGN, 1,
            Token.TokenType.MULTIPLY_ASSIGN, 1,
            Token.TokenType.DIVIDE_ASSIGN, 1,
            Token.TokenType.PLUS, 10,
            Token.TokenType.MINUS, 10,
            Token.TokenType.MULTIPLY, 20,
            Token.TokenType.DIVIDE, 20
    );

    private static final Map<Token.TokenType, String> COMPOUND_OPERATORS = Map.of(
            Token.TokenType.PLUS_ASSIGN, "+",
            Token.TokenType.MINUS_ASSIGN, "-",
            Token.TokenType.MULTIPLY_ASSIGN, "*",
            Token.TokenType.DIVIDE_ASSIGN, "/"
    );

    private final Lexer lexer;
    private List<Token> tokens;
    private int position;

    @Inject
    public PrattParser(Lexer lexer) {
        this.lexer = lexer;
    }

    @Override
    public List<Statement> parse(String input) {
        tokens = lexer.tokenize(input);
        position = 0;

        List<Statement> statements = new ArrayList<>();

        if (isNotAtEnd()) {
            statements.add(parseStatement());
        }
        // Ensure we're at EOF - no trailing tokens allowed
        if (isNotAtEnd() && current().type() != Token.TokenType.EOF) {
            throw new ParseException(
                    "Unexpected token after statement: %s at position %d".formatted(current(), current().position())
            );
        }

        return statements;
    }

    private Statement parseStatement() {
        // Check for assignment first: IDENTIFIER (= | += | -= | *= | /=)
        if (current().type() == Token.TokenType.IDENTIFIER) {
            int savedPosition = position;
            Token identifier = advance();

            // Regular assignment
            if (match(Token.TokenType.ASSIGN)) {
                Expression expr = parseExpression(0);
                return new Statement.Assignment(identifier.value(), expr);
            }

            // Compound assignment
            if (matchAny(Token.TokenType.PLUS_ASSIGN, Token.TokenType.MINUS_ASSIGN,
                    Token.TokenType.MULTIPLY_ASSIGN, Token.TokenType.DIVIDE_ASSIGN)) {
                Token.TokenType operatorType = previous().type();
                String op = COMPOUND_OPERATORS.get(operatorType);
                Expression expr = parseExpression(0);
                return new Statement.Assignment(
                        identifier.value(),
                        new Expression.CompoundAssignment(identifier.value(), op, expr)
                );
            }

            // Not an assignment, backtrack
            position = savedPosition;
        }

        // Expression statement
        Expression expr = parseExpression(0);
        return new Statement.ExpressionStatement(expr);
    }

    private Expression parseExpression(int minPrecedence) {
        Expression left = parsePrefix();

        while (isNotAtEnd() && getPrecedence(current().type()) > minPrecedence) {
            Token operator = advance();
            int precedence = getPrecedence(operator.type());
            Expression right = parseExpression(precedence);
            left = new Expression.BinaryOperation(left, operator.value(), right);
        }

        return left;
    }

    private Expression parsePrefix() {
        Token token = current();

        // Pre-increment/decrement
        if (token.type() == Token.TokenType.INCREMENT ||
                token.type() == Token.TokenType.DECREMENT) {
            String operator = advance().value();
            Token variable = consume(Token.TokenType.IDENTIFIER, "Expected variable after " + operator);
            return new Expression.UnaryPrefix(operator, variable.value());
        }

        // Primary expression
        return parsePrimary();
    }

    private Expression parsePrimary() {
        Token token = current();

        // Number
        if (match(Token.TokenType.NUMBER)) {
            return new Expression.NumberLiteral(Integer.parseInt(previous().value()));
        }

        // Variable (with optional postfix)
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
            Expression expr = parseExpression(0);
            consume(Token.TokenType.RIGHT_PARENTHESIS, "Expected ')'");
            return expr;
        }

        throw new ParseException("Unexpected token: " + token + " at position " + token.position());
    }

    private int getPrecedence(Token.TokenType type) {
        return PRECEDENCE.getOrDefault(type, 0);
    }

    @SuppressWarnings("SameParameterValue")
    private boolean matchAny(Token.TokenType... types) {
        for (Token.TokenType type : types) {
            if (match(type)) {
                return true;
            }
        }
        return false;
    }

    // Token navigation helpers

    private boolean match(Token.TokenType type) {
        if (check(type)) {
            advance();
            return true;
        }
        return false;
    }

    private boolean check(Token.TokenType type) {
        return isNotAtEnd() && current().type() == type;
    }

    private Token advance() {
        if (isNotAtEnd()) position++;
        return previous();
    }

    private boolean isNotAtEnd() {
        return position < tokens.size() && current().type() != Token.TokenType.EOF;
    }

    private Token current() {
        if (position >= tokens.size()) {
            return tokens.getLast();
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
}