package org.xyz.taboola.calculator.evaluator;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xyz.taboola.calculator.operations.BinaryOperation;
import org.xyz.taboola.calculator.operations.OperationRegistry;
import org.xyz.taboola.calculator.operations.UnaryOperation;
import org.xyz.taboola.calculator.parser.Expression;
import org.xyz.taboola.calculator.parser.Statement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Evaluator Tests")
@ExtendWith(MockitoExtension.class)
class EvaluatorImplTest {

    @Mock
    private EvaluationContext context;

    @Mock
    private OperationRegistry registry;

    @InjectMocks
    private EvaluatorImpl evaluator;

    @Test
    @DisplayName("Should evaluate number literal")
    void testNumberLiteral() {
        Expression expr = new Expression.NumberLiteral(42);
        int result = evaluator.evaluateExpression(expr, context);
        assertThat(result).isEqualTo(42);
    }

    @Test
    @DisplayName("Should evaluate variable")
    void testVariable() {
        when(context.getVariable("x")).thenReturn(10);

        int result = evaluator.evaluateExpression(new Expression.Variable("x"), context);

        assertThat(result).isEqualTo(10);
        verify(context).getVariable("x");
    }

    @Test
    @DisplayName("Should evaluate binary operation")
    void testBinaryOperation() {
        var binaryOperation = mock(BinaryOperation.class);
        when(registry.getBinary("+")).thenReturn(binaryOperation);
        when(binaryOperation.execute(5, 3)).thenReturn(8);

        int result = evaluator.evaluateExpression(new Expression.BinaryOperation(
                new Expression.NumberLiteral(5),
                "+",
                new Expression.NumberLiteral(3)
        ), context);

        assertThat(result).isEqualTo(8);
        verify(registry).getBinary("+");
        verify(binaryOperation).execute(5, 3);
    }

    @Test
    @DisplayName("Should evaluate assignment statement")
    void testAssignment() {
        evaluator.evaluateStatement(new Statement.Assignment("x", new Expression.NumberLiteral(42)), context);

        verify(context).setVariable("x", 42);
    }

    @Test
    @DisplayName("Should evaluate expression statement")
    void testExpressionStatement() {
        var unaryOperation = mock(UnaryOperation.class);
        when(registry.getPrefix("++")).thenReturn(unaryOperation);
        when(unaryOperation.execute("i", context)).thenReturn(8);

        evaluator.evaluateStatement(new Statement.ExpressionStatement(
                new Expression.UnaryPrefix("++", "i")
        ), context);

        verify(registry).getPrefix("++");
        verify(unaryOperation).execute("i", context);
    }

    @Test
    @DisplayName("Should evaluate pre-increment correctly")
    void testPreIncrement() {
        var unaryOperation = mock(UnaryOperation.class);
        when(registry.getPrefix("++")).thenReturn(unaryOperation);
        when(unaryOperation.execute("i", context)).thenReturn(9);

        int result = evaluator.evaluateExpression(new Expression.UnaryPrefix("++", "i"), context);

        assertThat(result).isEqualTo(9);

        verify(registry).getPrefix("++");
        verify(unaryOperation).execute("i", context);
    }

    @Test
    @DisplayName("Should evaluate post-increment correctly")
    void testPostIncrement() {
        var unaryOperation = mock(UnaryOperation.class);
        when(registry.getPostfix("++")).thenReturn(unaryOperation);
        when(unaryOperation.execute("i", context)).thenReturn(8);

        int result = evaluator.evaluateExpression(new Expression.UnaryPostfix("i", "++"), context);

        assertThat(result).isEqualTo(8);

        verify(registry).getPostfix("++");
        verify(unaryOperation).execute("i", context);
    }

    @Test
    @DisplayName("Should evaluate compound assignment")
    void testCompoundAssignment() {
        when(context.getVariable("x")).thenReturn(10);
        BinaryOperation binaryOperation = mock(BinaryOperation.class);
        when(registry.getBinary("+")).thenReturn(binaryOperation);
        when(binaryOperation.execute(10, 5)).thenReturn(15);

        int result = evaluator.evaluateExpression(new Expression.CompoundAssignment("x",
                "+",
                new Expression.NumberLiteral(5)), context);

        assertThat(result).isEqualTo(15);

        verify(context).getVariable("x");
        verify(registry).getBinary("+");
        verify(binaryOperation).execute(10, 5);
        verify(context).setVariable("x", 15);
    }

    @Test
    @DisplayName("Should evaluate complex expression")
    void testComplexExpression() {
        UnaryOperation unaryOperation = mock(UnaryOperation.class);
        when(registry.getPostfix("++")).thenReturn(unaryOperation);
        when(unaryOperation.execute("i", context)).thenReturn(1);
        BinaryOperation binaryOperation = mock(BinaryOperation.class);
        when(registry.getBinary("+")).thenReturn(binaryOperation);
        when(binaryOperation.execute(1, 5)).thenReturn(6);

        int result = evaluator.evaluateExpression(new Expression.BinaryOperation(
                new Expression.UnaryPostfix("i", "++"),
                "+",
                new Expression.NumberLiteral(5)
        ), context);

        assertThat(result).isEqualTo(6); // 1 + 5

        verify(registry).getPostfix("++");
        verify(unaryOperation).execute("i", context);
        verify(registry).getBinary("+");
        verify(binaryOperation).execute(1, 5);
    }
}
