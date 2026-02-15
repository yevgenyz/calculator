package org.xyz.taboola.calculator.operations;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xyz.taboola.calculator.evaluator.EvaluationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Operations Tests")
@ExtendWith(MockitoExtension.class)
class OperationsTest {

    @Mock
    private EvaluationContext context;

    @Test
    @DisplayName("AddOperation should add two numbers")
    void testAdd() {
        int result = new AddOperation().execute(5, 3);

        assertThat(result).isEqualTo(8);
    }

    @Test
    @DisplayName("SubtractOperation should subtract two numbers")
    void testSubtract() {
        int result = new SubtractOperation().execute(10, 3);

        assertThat(result).isEqualTo(7);
    }

    @Test
    @DisplayName("MultiplyOperation should multiply two numbers")
    void testMultiply() {
        int result = new MultiplyOperation().execute(4, 3);

        assertThat(result).isEqualTo(12);
    }

    @Test
    @DisplayName("DivideOperation should divide two numbers")
    void testDivide() {
        int result = new DivideOperation().execute(21, 4);

        assertThat(result).isEqualTo(5);
    }

    @Test
    @DisplayName("DivideOperation should throw on division by zero")
    void testDivideByZero() {
        assertThatThrownBy(() -> new DivideOperation().execute(10, 0))
                .isInstanceOf(ArithmeticException.class);
    }

    @Test
    @DisplayName("PreIncrementOperation should increment and return new value")
    void testPreIncrement() {
        when(context.getVariable("i")).thenReturn(5);

        int result = new PreIncrementOperation().execute("i", context);

        assertThat(result).isEqualTo(6);
        verify(context).setVariable("i", 6);
    }

    @Test
    @DisplayName("PostIncrementOperation should return old value then increment")
    void testPostIncrement() {
        when(context.getVariable("i")).thenReturn(5);

        int result = new PostIncrementOperation().execute("i", context);

        assertThat(result).isEqualTo(5); // Old value
        verify(context).setVariable("i", 6);
    }

    @Test
    @DisplayName("PreDecrementOperation should decrement and return new value")
    void testPreDecrement() {
        when(context.getVariable("i")).thenReturn(5);

        int result = new PreDecrementOperation().execute("i", context);

        assertThat(result).isEqualTo(4);
        verify(context).setVariable("i", 4);
    }

    @Test
    @DisplayName("PostDecrementOperation should return old value then decrement")
    void testPostDecrement() {
        when(context.getVariable("i")).thenReturn(5);

        int result = new PostDecrementOperation().execute("i", context);

        assertThat(result).isEqualTo(5); // Old value
        verify(context).setVariable("i", 4);
    }
}
