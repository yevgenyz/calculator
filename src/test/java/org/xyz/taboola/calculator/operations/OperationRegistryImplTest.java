package org.xyz.taboola.calculator.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OperationRegistryImplTest {

    private OperationRegistryImpl underTest;

    @BeforeEach
    void setup() {
        underTest = new OperationRegistryImpl();
    }

    @Test
    void registerBinary() {
        BinaryOperation operation = mock(BinaryOperation.class);
        when(operation.getOperator()).thenReturn("#");

        underTest.registerBinary(operation);
        assertThat(underTest.getBinary("#")).isSameAs(operation);
    }

    @Test
    void registerPrefixUnary() {
        UnaryOperation operation = mock(UnaryOperation.class);
        when(operation.getOperator()).thenReturn("#");
        when(operation.isPrefix()).thenReturn(true);

        underTest.registerUnary(operation);
        assertThat(underTest.getPrefix("#")).isSameAs(operation);
    }

    @Test
    void registerPostfixUnary() {
        UnaryOperation operation = mock(UnaryOperation.class);
        when(operation.getOperator()).thenReturn("#");
        when(operation.isPrefix()).thenReturn(false);

        underTest.registerUnary(operation);
        assertThat(underTest.getPostfix("#")).isSameAs(operation);
    }

    @Test
    void getUnknownBinary() {
        assertThatThrownBy(() -> underTest.getBinary("unknown"))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessageContaining("Unknown binary operator");
    }

    @Test
    void getUnknownPrefix() {
        assertThatThrownBy(() -> underTest.getPrefix("unknown"))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessageContaining("Unknown prefix operator");
    }

    @Test
    void getUnknownPostfix() {
        assertThatThrownBy(() -> underTest.getPostfix("unknown"))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessageContaining("Unknown postfix operator");
    }
}