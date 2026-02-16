package org.xyz.taboola.calculator.parser;

import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.List;

/**
 * State Machine Parser implementation.
 * <p>
 * Key advantages:
 * - Very explicit control flow - easy to debug
 * - Clear state transitions
 * - Good for understanding parser behavior
 * - Each state handles specific parsing context
 * <p>
 * States:
 * - START: Beginning of statement
 * - IDENTIFIER_SEEN: Saw identifier, could be assignment or expression
 * - ASSIGNMENT_OP_SEEN: Saw =, +=, etc., now parsing right side
 * - EXPRESSION: Parsing expression
 * - DONE: Statement complete
 */
final class StateMachineParser implements Parser {

    private enum State {
        START,              // Beginning of statement
        IDENTIFIER_SEEN,    // Saw identifier (could be assignment or expression)
        ASSIGNMENT_OP_SEEN, // Saw assignment operator
        EXPRESSION,         // Parsing expression
        BINARY_OP_SEEN,     // Saw binary operator (+, -, *, /)
        DONE                // Statement complete
    }

    private record ParseContext(
            State state,
            Expression currentExpr,
            String assignmentVar,
            String assignmentOp,
            List<Expression> exprStack,
            List<String> opStack
    ) {
        ParseContext withState(State newState) {
            return new ParseContext(newState, currentExpr, assignmentVar, assignmentOp, exprStack, opStack);
        }

        ParseContext withExpr(Expression expr) {
            return new ParseContext(state, expr, assignmentVar, assignmentOp, exprStack, opStack);
        }

        ParseContext withAssignment(String var, String op) {
            return new ParseContext(state, currentExpr, var, op, exprStack, opStack);
        }
    }

    private final Lexer lexer;
    private List<Token> tokens;
    private int position;

    @Inject
    public StateMachineParser(Lexer lexer) {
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
        ParseContext ctx = new ParseContext(
                State.START,
                null,
                null,
                null,
                new ArrayList<>(),
                new ArrayList<>()
        );

        while (ctx.state != State.DONE) {
            Token token = current();

            ctx = switch (ctx.state) {
                case START -> handleStart(ctx, token);
                case IDENTIFIER_SEEN -> handleIdentifierSeen(ctx, token);
                case ASSIGNMENT_OP_SEEN -> handleAssignmentOpSeen(ctx, token);
                case EXPRESSION -> handleExpression(ctx, token);
                case BINARY_OP_SEEN -> handleBinaryOpSeen(ctx, token);
                // Should not happen
                default -> throw new IllegalStateException("Unexpected value: " + ctx.state);
            };
        }

        // Build final statement
        Expression finalExpr = buildFinalExpression(ctx);

        if (ctx.assignmentVar != null) {
            if (ctx.assignmentOp.equals("=")) {
                return new Statement.Assignment(ctx.assignmentVar, finalExpr);
            } else {
                // Compound assignment
                return new Statement.Assignment(
                        ctx.assignmentVar,
                        new Expression.CompoundAssignment(ctx.assignmentVar, ctx.assignmentOp, finalExpr)
                );
            }
        }

        return new Statement.ExpressionStatement(finalExpr);
    }

    private ParseContext handleStart(ParseContext ctx, Token token) {
        return switch (token.type()) {
            case IDENTIFIER -> {
                advance();
                yield ctx.withExpr(new Expression.Variable(token.value()))
                         .withState(State.IDENTIFIER_SEEN);
            }
            case NUMBER -> {
                advance();
                yield ctx.withExpr(new Expression.NumberLiteral(Integer.parseInt(token.value())))
                         .withState(State.EXPRESSION);
            }
            case INCREMENT, DECREMENT -> {
                String op = advance().value();
                Token var = consume(Token.TokenType.IDENTIFIER, "Expected variable after " + op);
                yield ctx.withExpr(new Expression.UnaryPrefix(op, var.value()))
                         .withState(State.EXPRESSION);
            }
            case LEFT_PARENTHESIS -> {
                advance();
                Expression expr = parseParenthesizedExpression();
                yield ctx.withExpr(expr).withState(State.EXPRESSION);
            }
            default -> throw new ParseException("Unexpected token: " + token);
        };
    }

    private ParseContext handleIdentifierSeen(ParseContext ctx, Token token) {
        if (!(ctx.currentExpr instanceof Expression.Variable(String name))) {
            throw new ParseException("Expected variable");
        }

        return switch (token.type()) {
            case ASSIGN -> {
                advance();
                yield ctx.withAssignment(name, "=")
                         .withState(State.ASSIGNMENT_OP_SEEN);
            }
            case PLUS_ASSIGN, MINUS_ASSIGN, MULTIPLY_ASSIGN, DIVIDE_ASSIGN -> {
                String op = token.value().substring(0, 1); // Extract +, -, *, /
                advance();
                yield ctx.withAssignment(name, op)
                         .withState(State.ASSIGNMENT_OP_SEEN);
            }
            case INCREMENT -> {
                advance();
                yield ctx.withExpr(new Expression.UnaryPostfix(name, "++"))
                         .withState(State.DONE);
            }
            case DECREMENT -> {
                advance();
                yield ctx.withExpr(new Expression.UnaryPostfix(name, "--"))
                         .withState(State.DONE);
            }
            case PLUS, MINUS, MULTIPLY, DIVIDE -> {
                ctx.exprStack.add(ctx.currentExpr);
                ctx.opStack.add(token.value());
                advance();
                yield ctx.withState(State.BINARY_OP_SEEN);
            }
            case EOF -> ctx.withState(State.DONE);
            default -> throw new ParseException("Unexpected token after identifier: " + token);
        };
    }

    private ParseContext handleAssignmentOpSeen(ParseContext ctx, Token token) {
        Expression rightExpr = parseExpressionFully();
        return ctx.withExpr(rightExpr).withState(State.DONE);
    }

    private ParseContext handleExpression(ParseContext ctx, Token token) {
        return switch (token.type()) {
            case PLUS, MINUS, MULTIPLY, DIVIDE -> {
                ctx.exprStack.add(ctx.currentExpr);
                ctx.opStack.add(token.value());
                advance();
                yield ctx.withState(State.BINARY_OP_SEEN);
            }
            case EOF -> ctx.withState(State.DONE);
            default -> throw new ParseException("Unexpected token in expression: " + token);
        };
    }

    private ParseContext handleBinaryOpSeen(ParseContext ctx, Token token) {
        Expression rightExpr = parsePrimaryExpression();

        // Build binary operation
        Expression leftExpr = ctx.exprStack.removeLast();
        String operator = ctx.opStack.removeLast();
        Expression binOp = new Expression.BinaryOperation(leftExpr, operator, rightExpr);

        // Check for more operators
        if (isNotAtEnd() && isBinaryOperator(current().type())) {
            return ctx.withExpr(binOp).withState(State.EXPRESSION);
        }

        return ctx.withExpr(binOp).withState(State.DONE);
    }

    private Expression buildFinalExpression(ParseContext ctx) {
        Expression result = ctx.currentExpr;

        // Process remaining operators on stack
        while (!ctx.opStack.isEmpty()) {
            Expression right = result;
            Expression left = ctx.exprStack.removeLast();
            String operator = ctx.opStack.removeLast();
            result = new Expression.BinaryOperation(left, operator, right);
        }

        return result;
    }

    private Expression parsePrimaryExpression() {
        Token token = current();

        return switch (token.type()) {
            case NUMBER -> {
                advance();
                yield new Expression.NumberLiteral(Integer.parseInt(token.value()));
            }
            case IDENTIFIER -> {
                advance();
                String name = token.value();

                // Check for postfix
                if (match(Token.TokenType.INCREMENT)) {
                    yield new Expression.UnaryPostfix(name, "++");
                }
                if (match(Token.TokenType.DECREMENT)) {
                    yield new Expression.UnaryPostfix(name, "--");
                }

                yield new Expression.Variable(name);
            }
            case LEFT_PARENTHESIS -> {
                advance();
                yield parseParenthesizedExpression();
            }
            default -> throw new ParseException("Unexpected token: " + token);
        };
    }

    private Expression parseExpressionFully() {
        // Use recursive descent for right side of assignment to handle precedence correctly
        return parseAdditiveExpression();
    }

    private Expression parseAdditiveExpression() {
        Expression left = parseMultiplicativeExpression();

        while (match(Token.TokenType.PLUS) || match(Token.TokenType.MINUS)) {
            String op = previous().value();
            Expression right = parseMultiplicativeExpression();
            left = new Expression.BinaryOperation(left, op, right);
        }

        return left;
    }

    private Expression parseMultiplicativeExpression() {
        Expression left = parseUnaryExpression();

        while (match(Token.TokenType.MULTIPLY) || match(Token.TokenType.DIVIDE)) {
            String op = previous().value();
            Expression right = parseUnaryExpression();
            left = new Expression.BinaryOperation(left, op, right);
        }

        return left;
    }

    private Expression parseUnaryExpression() {
        if (match(Token.TokenType.INCREMENT) || match(Token.TokenType.DECREMENT)) {
            String op = previous().value();
            Token var = consume(Token.TokenType.IDENTIFIER, "Expected variable");
            return new Expression.UnaryPrefix(op, var.value());
        }

        return parsePrimaryExpression();
    }

    private Expression parseParenthesizedExpression() {
        Expression expr = parseExpressionFully();
        consume(Token.TokenType.RIGHT_PARENTHESIS, "Expected ')'");
        return expr;
    }

    private boolean isBinaryOperator(Token.TokenType type) {
        return type == Token.TokenType.PLUS ||
                type == Token.TokenType.MINUS ||
                type == Token.TokenType.MULTIPLY ||
                type == Token.TokenType.DIVIDE;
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
