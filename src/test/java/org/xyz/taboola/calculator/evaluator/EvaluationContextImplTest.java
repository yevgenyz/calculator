package org.xyz.taboola.calculator.evaluator;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EvaluationContextImplTest {

    private final EvaluationContextImpl underTest = new EvaluationContextImpl();

    @Test
    void getVariable() {
        underTest.setVariable("x", 777);

        int result = underTest.getVariable("x");

        assertThat(result).isEqualTo(777);
    }

    @Test
    void getNonexistentVariable() {
        assertThatThrownBy(() -> underTest.getVariable("nonexistent_var"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("not initialized");
    }

    @Test
    void getAllVariables() {
        underTest.setVariable("x", 777);
        underTest.setVariable("y", 666);

        Map<String, Integer> result = underTest.getAllVariables();

        assertThat(result).isEqualTo(Map.of("x", 777, "y", 666));
    }

    @Test
    void hasVariable() {
        underTest.setVariable("x", 777);

        assertThat(underTest.hasVariable("x")).isTrue();
        assertThat(underTest.hasVariable("y")).isFalse();
    }
}