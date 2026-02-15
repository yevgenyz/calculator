package org.xyz.taboola.calculator.renderer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xyz.taboola.calculator.evaluator.ReadOnlyEvaluationContext;

import java.util.Collections;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@DisplayName("OutputRenderer Tests")
@ExtendWith(MockitoExtension.class)
class OutputRendererTest {

    private final OutputRenderer renderer = new OutputRenderer();

    @Mock
    private ReadOnlyEvaluationContext context;

    @Test
    @DisplayName("Should render empty context")
    void testEmptyContext() {
        when(context.getAllVariables()).thenReturn(Collections.emptyMap());

        String result = renderer.render(context);

        assertThat(result).isEqualTo("()");
    }

    @Test
    @DisplayName("Should render single variable")
    void testSingleVariable() {
        when(context.getAllVariables()).thenReturn(Map.of("x", 42));
        String result = renderer.render(context);
        assertThat(result).isEqualTo("(x=42)");
    }

    @Test
    @DisplayName("Should render multiple variables in alphabetical order")
    void testMultipleVariables() {
        when(context.getAllVariables()).thenReturn(Map.of(
                "z", 1,
                "a", 2,
                "m", 3
        ));

        String result = renderer.render(context);
        assertThat(result).isEqualTo("(a=2,m=3,z=1)");
    }

    @Test
    @DisplayName("Should render correct format from requirements")
    void testRequirementsFormat() {
        when(context.getAllVariables()).thenReturn(Map.of(
                "i", 82,
                "j", 1,
                "x", 6,
                "y", 80
        ));
        String result = renderer.render(context);
        assertThat(result).isEqualTo("(i=82,j=1,x=6,y=80)");
    }
}
