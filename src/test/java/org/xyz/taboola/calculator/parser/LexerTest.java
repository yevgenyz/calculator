package org.xyz.taboola.calculator.parser;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Lexer Tests")
class LexerTest {
    private final Lexer lexer = new LexerImpl();

    @Test
    @DisplayName("Should tokenize numbers")
    void testNumbers() {
        List<Token> tokens = lexer.tokenize("42 123 0");

        assertThat(tokens).hasSize(4); // 3 numbers + EOF
        assertThat(tokens.get(0).type()).isEqualTo(Token.TokenType.NUMBER);
        assertThat(tokens.get(0).value()).isEqualTo("42");
        assertThat(tokens.get(1).value()).isEqualTo("123");
        assertThat(tokens.get(2).value()).isEqualTo("0");
    }

    @Test
    @DisplayName("Should tokenize identifiers")
    void testIdentifiers() {
        List<Token> tokens = lexer.tokenize("x myVar _test var123");

        assertThat(tokens).hasSize(5); // 4 identifiers + EOF
        assertThat(tokens.get(0).type()).isEqualTo(Token.TokenType.IDENTIFIER);
        assertThat(tokens.get(0).value()).isEqualTo("x");
        assertThat(tokens.get(1).value()).isEqualTo("myVar");
        assertThat(tokens.get(2).value()).isEqualTo("_test");
    }

    @Test
    @DisplayName("Should tokenize operators")
    void testOperators() {
        List<Token> tokens = lexer.tokenize("+ - * / = ( )");

        assertThat(tokens.get(0).type()).isEqualTo(Token.TokenType.PLUS);
        assertThat(tokens.get(1).type()).isEqualTo(Token.TokenType.MINUS);
        assertThat(tokens.get(2).type()).isEqualTo(Token.TokenType.MULTIPLY);
        assertThat(tokens.get(3).type()).isEqualTo(Token.TokenType.DIVIDE);
        assertThat(tokens.get(4).type()).isEqualTo(Token.TokenType.ASSIGN);
        assertThat(tokens.get(5).type()).isEqualTo(Token.TokenType.LEFT_PARENTHESIS);
        assertThat(tokens.get(6).type()).isEqualTo(Token.TokenType.RIGHT_PARENTHESIS);
    }

    @Test
    @DisplayName("Should tokenize two-character operators")
    void testTwoCharOperators() {
        Lexer lexer = new LexerImpl();
        List<Token> tokens = lexer.tokenize("++ -- += -= *= /=");

        assertThat(tokens.get(0).type()).isEqualTo(Token.TokenType.INCREMENT);
        assertThat(tokens.get(1).type()).isEqualTo(Token.TokenType.DECREMENT);
        assertThat(tokens.get(2).type()).isEqualTo(Token.TokenType.PLUS_ASSIGN);
        assertThat(tokens.get(3).type()).isEqualTo(Token.TokenType.MINUS_ASSIGN);
        assertThat(tokens.get(4).type()).isEqualTo(Token.TokenType.MULTIPLY_ASSIGN);
        assertThat(tokens.get(5).type()).isEqualTo(Token.TokenType.DIVIDE_ASSIGN);
    }

    @Test
    @DisplayName("Should tokenize complete expression")
    void testCompleteExpression() {
        List<Token> tokens = lexer.tokenize("x = i++ + 5");

        assertThat(tokens).extracting(Token::type).containsExactly(
                Token.TokenType.IDENTIFIER,
                Token.TokenType.ASSIGN,
                Token.TokenType.IDENTIFIER,
                Token.TokenType.INCREMENT,
                Token.TokenType.PLUS,
                Token.TokenType.NUMBER,
                Token.TokenType.EOF
        );
    }

    @Test
    @DisplayName("Should handle whitespace correctly")
    void testWhitespace() {
        List<Token> tokens = lexer.tokenize("  x  =  5  ");

        assertThat(tokens).hasSize(4); // x, =, 5, EOF
    }

    @Test
    @DisplayName("Should throw exception on unexpected character")
    void testUnexpectedCharacter() {
        assertThatThrownBy(() -> lexer.tokenize("x @ 5"))
                .isInstanceOf(ParseException.class)
                .hasMessageContaining("Unexpected character");
    }

    @DisplayName("Should return EOF for an empty input")
    @ParameterizedTest
    @CsvSource(value = {
            "''",
            "'  \t'",
            "null"
    }, nullValues = "null")
    void testEmptyInput(String input) {
        assertThat(lexer.tokenize(input))
                .hasSize(1)
                .element(0)
                .extracting(Token::type)
                .isEqualTo(Token.TokenType.EOF);
    }
}
