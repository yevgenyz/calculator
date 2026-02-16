package org.xyz.taboola.calculator.parser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

abstract class ParserTest {
    private Parser parser;

    @BeforeEach
    void setUp() {
        Lexer lexer = new LexerImpl();
        parser = createParser(lexer);
    }

    abstract protected Parser createParser(Lexer lexer);

    @Test
    @DisplayName("Should parse simple assignment")
    void testSimpleAssignment() {
        Statement statement = parser.parse("x = 5");

        assertThat(statement).isInstanceOf(Statement.Assignment.class);

        Statement.Assignment assignment = (Statement.Assignment) statement;
        assertThat(assignment.variable()).isEqualTo("x");
        assertThat(assignment.expression()).isInstanceOf(Expression.NumberLiteral.class);
    }

    @Test
    @DisplayName("Should parse binary operation")
    void testBinaryOperation() {
        Statement statement = parser.parse("x = 5 + 3");

        assertThat(statement).isInstanceOf(Statement.Assignment.class);
        Statement.Assignment assignment = (Statement.Assignment) statement;
        assertThat(assignment.expression()).isInstanceOf(Expression.BinaryOperation.class);

        Expression.BinaryOperation binOp = (Expression.BinaryOperation) assignment.expression();
        assertThat(binOp.operator()).isEqualTo("+");
    }

    @Test
    @DisplayName("Should parse pre-increment")
    void testPreIncrement() {
        Statement statement = parser.parse("j = ++i");

        assertThat(statement).isInstanceOf(Statement.Assignment.class);
        Statement.Assignment assignment = (Statement.Assignment) statement;
        assertThat(assignment.expression()).isInstanceOf(Expression.UnaryPrefix.class);

        Expression.UnaryPrefix unary = (Expression.UnaryPrefix) assignment.expression();
        assertThat(unary.operator()).isEqualTo("++");
        assertThat(unary.variable()).isEqualTo("i");
    }

    @Test
    @DisplayName("Should parse post-increment")
    void testPostIncrement() {
        Statement statement = parser.parse("j = i++");

        assertThat(statement).isInstanceOf(Statement.Assignment.class);
        Statement.Assignment assignment = (Statement.Assignment) statement;
        assertThat(assignment.expression()).isInstanceOf(Expression.UnaryPostfix.class);

        Expression.UnaryPostfix unary = (Expression.UnaryPostfix) assignment.expression();
        assertThat(unary.operator()).isEqualTo("++");
        assertThat(unary.variable()).isEqualTo("i");
    }

    @Test
    @DisplayName("Should parse expression statement")
    void testExpressionStatement() {
        Statement statement = parser.parse("++i");

        assertThat(statement).isInstanceOf(Statement.ExpressionStatement.class);
        Statement.ExpressionStatement stmt = (Statement.ExpressionStatement) statement;
        assertThat(stmt.expression()).isInstanceOf(Expression.UnaryPrefix.class);
    }

    @Test
    @DisplayName("Should parse compound assignment")
    void testCompoundAssignment() {
        Statement statement = parser.parse("x += 5");

        assertThat(statement).isInstanceOf(Statement.Assignment.class);
        Statement.Assignment assignment = (Statement.Assignment) statement;
        assertThat(assignment.variable()).isEqualTo("x");
        assertThat(assignment.expression()).isInstanceOf(Expression.CompoundAssignment.class);
    }

    @Test
    @DisplayName("Should parse parentheses")
    void testParentheses() {
        Statement statement = parser.parse("x = (5 + 3) * 2");

        assertThat(statement).isNotNull();
    }

    @Test
    @DisplayName("Should respect operator precedence")
    void testOperatorPrecedence() {
        Statement statement = parser.parse("x = 2 + 3 * 4");

        assertThat(statement).isInstanceOf(Statement.Assignment.class);
        Statement.Assignment assignment = (Statement.Assignment) statement;
        Expression.BinaryOperation expr = (Expression.BinaryOperation) assignment.expression();

        // Should be (2 + (3 * 4)), so outer operator is +
        assertThat(expr.operator()).isEqualTo("+");
        assertThat(expr.right()).isInstanceOf(Expression.BinaryOperation.class);
    }

    @Test
    @DisplayName("Should throw on unmatched opening parenthesis")
    void testUnmatchedOpenParenthesis() {
        assertThatThrownBy(() -> parser.parse("x = (5 + 3"))
                .isInstanceOf(ParseException.class)
                .hasMessageContaining("Expected ')'")
                .hasMessageContaining("at position");
    }

    @Test
    @DisplayName("Should throw on unmatched closing parenthesis")
    void testUnmatchedCloseParenthesis() {
        assertThatThrownBy(() -> parser.parse("x = 5 + 3)"))
                .isInstanceOf(ParseException.class);
    }

    @Test
    @DisplayName("Should throw on invalid syntax - missing operand")
    void testMissingOperand() {
        assertThatThrownBy(() -> parser.parse("x = 5 +"))
                .isInstanceOf(ParseException.class)
                .hasMessageContaining("Unexpected");
    }

    @Test
    @DisplayName("Should throw on invalid syntax - double operators")
    void testDoubleOperators() {
        assertThatThrownBy(() -> parser.parse("x = 5 + * 3"))
                .isInstanceOf(ParseException.class);
    }

    @Test
    @DisplayName("Should throw on empty assignment")
    void testEmptyAssignment() {
        assertThatThrownBy(() -> parser.parse("x ="))
                .isInstanceOf(ParseException.class);
    }

    @Test
    @DisplayName("Should throw on unexpected token")
    void testUnexpectedToken() {
        assertThatThrownBy(() -> parser.parse("i=j++ 777 "))
                .isInstanceOf(ParseException.class)
                .hasMessageContaining("Unexpected token after statement: Token(NUMBER, '777', pos=6) at position 6");
    }

    @DisplayName("Should return empty list for an empty input")
    @ParameterizedTest
    @CsvSource(value = {
            "''",
            "'  \t'",
            "null"
    }, nullValues = "null")
    void testEmptyString(String input) {
        assertThat(parser.parse(input)).isNull();
    }
}
