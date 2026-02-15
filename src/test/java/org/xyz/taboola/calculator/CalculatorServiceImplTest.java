package org.xyz.taboola.calculator;

import jakarta.inject.Provider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xyz.taboola.calculator.evaluator.EvaluationContext;
import org.xyz.taboola.calculator.evaluator.Evaluator;
import org.xyz.taboola.calculator.evaluator.ReadOnlyEvaluationContext;
import org.xyz.taboola.calculator.parser.Expression;
import org.xyz.taboola.calculator.parser.Parser;
import org.xyz.taboola.calculator.parser.Statement;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("CalculatorService Tests")
@ExtendWith(MockitoExtension.class)
class CalculatorServiceImplTest {

    @Mock
    private Provider<Parser> parserProvider;

    @Mock
    private Evaluator evaluator;

    @Mock
    private Provider<EvaluationContext> contextProvider;

    @Mock
    private Parser parser;
    @Mock
    private EvaluationContext context;

    private CalculatorServiceImpl underTest;

    @BeforeEach
    void setUp() {
        underTest = new CalculatorServiceImpl(parserProvider, evaluator, contextProvider);
    }

    @Test
    @DisplayName("Should evaluate single expression")
    void testEvaluateSingleExpression() {
        // Arrange
        Statement statement = new Statement.Assignment("x", new Expression.NumberLiteral(5));

        when(parserProvider.get()).thenReturn(parser);
        when(contextProvider.get()).thenReturn(context);
        when(parser.parse("x = 5")).thenReturn(List.of(statement));

        // Act
        ReadOnlyEvaluationContext result = underTest.evaluate(List.of("x = 5"));

        // Assert
        assertThat(result).isNotNull();
        verify(parserProvider).get();
        verify(contextProvider).get();
        verify(parser).parse("x = 5");
        verify(evaluator).evaluateStatement(eq(statement), eq(context));
    }

    @Test
    @DisplayName("Should evaluate multiple expressions")
    void testEvaluateMultipleExpressions() {
        // Arrange
        Parser parser1 = mock(Parser.class);
        Parser parser2 = mock(Parser.class);
        EvaluationContext context = mock(EvaluationContext.class);

        Statement stmt1 = new Statement.Assignment("x", new Expression.NumberLiteral(5));
        Statement stmt2 = new Statement.Assignment("y", new Expression.NumberLiteral(10));

        when(parserProvider.get()).thenReturn(parser1, parser2);
        when(contextProvider.get()).thenReturn(context);
        when(parser1.parse("x = 5")).thenReturn(List.of(stmt1));
        when(parser2.parse("y = 10")).thenReturn(List.of(stmt2));

        // Act
        ReadOnlyEvaluationContext result = underTest.evaluate(List.of("x = 5", "y = 10"));

        // Assert
        assertThat(result).isNotNull();
        verify(parserProvider, times(2)).get();
        verify(contextProvider).get();
        verify(parser1).parse("x = 5");
        verify(parser2).parse("y = 10");
        verify(evaluator).evaluateStatement(eq(stmt1), eq(context));
        verify(evaluator).evaluateStatement(eq(stmt2), eq(context));
    }

    @Test
    @DisplayName("Should skip null expressions")
    void testSkipNullExpressions() {
        // Arrange
        Statement statement = new Statement.Assignment("x", new Expression.NumberLiteral(5));

        when(parserProvider.get()).thenReturn(parser);
        when(contextProvider.get()).thenReturn(context);
        when(parser.parse("x = 5")).thenReturn(List.of(statement));

        // Act
        underTest.evaluate(Arrays.asList(null, "x = 5", null));

        // Assert
        verify(parserProvider, times(1)).get(); // Only once for non-null
        verify(parser, times(1)).parse("x = 5");
        verify(evaluator, times(1)).evaluateStatement(any(), any());
    }

    @Test
    @DisplayName("Should skip empty expressions")
    void testSkipEmptyExpressions() {
        // Arrange
        Statement statement = new Statement.Assignment("x", new Expression.NumberLiteral(5));

        when(parserProvider.get()).thenReturn(parser);
        when(contextProvider.get()).thenReturn(context);
        when(parser.parse("x = 5")).thenReturn(List.of(statement));

        // Act
        underTest.evaluate(List.of("", "  ", "x = 5", "\t"));

        // Assert
        verify(parserProvider, times(1)).get();
        verify(parser, times(1)).parse("x = 5");
        verify(evaluator, times(1)).evaluateStatement(any(), any());
    }

    @Test
    @DisplayName("Should handle multiple statements per expression")
    void testMultipleStatementsPerExpression() {
        // Arrange
        Statement stmt1 = new Statement.Assignment("x", new Expression.NumberLiteral(5));
        Statement stmt2 = new Statement.Assignment("y", new Expression.NumberLiteral(10));

        when(parserProvider.get()).thenReturn(parser);
        when(contextProvider.get()).thenReturn(context);
        when(parser.parse("x = 5; y = 10")).thenReturn(List.of(stmt1, stmt2));

        // Act
        underTest.evaluate(List.of("x = 5; y = 10"));

        // Assert
        verify(evaluator).evaluateStatement(eq(stmt1), eq(context));
        verify(evaluator).evaluateStatement(eq(stmt2), eq(context));
    }

    @Test
    @DisplayName("Should return context as ReadOnlyEvaluationContext")
    void testReturnReadOnlyContext() {
        // Arrange
        when(contextProvider.get()).thenReturn(context);

        // Act
        ReadOnlyEvaluationContext result = underTest.evaluate(List.of());

        // Assert
        assertThat(result).isSameAs(context);
        assertThat(result).isInstanceOf(ReadOnlyEvaluationContext.class);
    }

    @Test
    @DisplayName("Should handle empty expression list")
    void testEmptyExpressionList() {
        // Arrange
        when(contextProvider.get()).thenReturn(context);

        // Act
        ReadOnlyEvaluationContext result = underTest.evaluate(List.of());

        // Assert
        assertThat(result).isNotNull();
        verify(contextProvider).get();
        verify(parserProvider, never()).get();
        verify(evaluator, never()).evaluateStatement(any(), any());
    }

    @Test
    @DisplayName("Should create new parser for each expression")
    void testNewParserPerExpression() {
        // Arrange
        Parser parser1 = mock(Parser.class);
        Parser parser2 = mock(Parser.class);
        Parser parser3 = mock(Parser.class);
        EvaluationContext context = mock(EvaluationContext.class);

        when(parserProvider.get()).thenReturn(parser1, parser2, parser3);
        when(contextProvider.get()).thenReturn(context);
        when(parser1.parse(any())).thenReturn(List.of());
        when(parser2.parse(any())).thenReturn(List.of());
        when(parser3.parse(any())).thenReturn(List.of());

        // Act
        underTest.evaluate(List.of("a", "b", "c"));

        // Assert
        verify(parserProvider, times(3)).get();
        verify(parser1).parse("a");
        verify(parser2).parse("b");
        verify(parser3).parse("c");
    }

    @Test
    @DisplayName("Should use single context for all expressions")
    void testSingleContextForAll() {
        // Arrange
        Parser parser1 = mock(Parser.class);
        Parser parser2 = mock(Parser.class);
        EvaluationContext context = mock(EvaluationContext.class);

        Statement stmt1 = new Statement.Assignment("x", new Expression.NumberLiteral(5));
        Statement stmt2 = new Statement.Assignment("y", new Expression.NumberLiteral(10));

        when(parserProvider.get()).thenReturn(parser1, parser2);
        when(contextProvider.get()).thenReturn(context);
        when(parser1.parse(any())).thenReturn(List.of(stmt1));
        when(parser2.parse(any())).thenReturn(List.of(stmt2));

        // Act
        underTest.evaluate(List.of("x = 5", "y = 10"));

        // Assert
        verify(contextProvider, times(1)).get(); // Only once
        verify(evaluator, times(2)).evaluateStatement(any(), eq(context)); // Same context
    }
}