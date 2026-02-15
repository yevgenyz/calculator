package org.xyz.taboola.calculator.integration;

import com.google.inject.Guice;
import com.google.inject.Injector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.xyz.taboola.calculator.CalculatorModule;
import org.xyz.taboola.calculator.CalculatorService;
import org.xyz.taboola.calculator.operations.AddOperation;
import org.xyz.taboola.calculator.operations.DivideOperation;
import org.xyz.taboola.calculator.operations.MultiplyOperation;
import org.xyz.taboola.calculator.operations.OperationRegistry;
import org.xyz.taboola.calculator.operations.PostIncrementOperation;
import org.xyz.taboola.calculator.operations.PreIncrementOperation;
import org.xyz.taboola.calculator.operations.SubtractOperation;
import org.xyz.taboola.calculator.renderer.Renderer;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Tag("integration")
@DisplayName("Integration Tests")
class IntegrationTest {

    private Injector injector;
    private CalculatorService calculatorService;
    private Renderer renderer;

    @BeforeEach
    void setUp() {
        injector = Guice.createInjector(new CalculatorModule());
        calculatorService = injector.getInstance(CalculatorService.class);
        renderer = injector.getInstance(Renderer.class);
    }
    
    private String evaluateExpressions(List<String> expressions) {
        var result = calculatorService.evaluate(expressions);
        
        return renderer.render(result);
    }
    
    @Test
    @DisplayName("Should evaluate requirements example correctly")
    void testRequirementsExample() {
        List<String> expressions = List.of(
            "i = 0",
            "j = ++i",
            "x = i++ + 5",
            "y = (5 + 3) * 10",
            "i += y"
        );
        
        String result = evaluateExpressions(expressions);
        assertThat(result).isEqualTo("(i=82,j=1,x=6,y=80)");
    }
    
    @Test
    @DisplayName("Should handle expression statements (no assignment)")
    void testExpressionStatements() {
        List<String> expressions = List.of(
            "i = 0",
            "++i",
            "i++",
            "--i"
        );
        
        String result = evaluateExpressions(expressions);
        // After: i=0, ++i (i=1), i++ (i=2), --i (i=1)
        assertThat(result).isEqualTo("(i=1)");
    }
    
    @Test
    @DisplayName("Should handle basic arithmetic")
    void testBasicArithmetic() {
        List<String> expressions = List.of(
            "a = 10 + 5",
            "b = 20 - 8",
            "c = 4 * 3",
            "d = 20 / 4"
        );
        
        String result = evaluateExpressions(expressions);
        assertThat(result).isEqualTo("(a=15,b=12,c=12,d=5)");
    }
    
    @Test
    @DisplayName("Should respect operator precedence")
    void testOperatorPrecedence() {
        List<String> expressions = List.of(
            "x = 2 + 3 * 4",      // 2 + 12 = 14
            "y = 10 - 6 / 2",     // 10 - 3 = 7
            "z = (2 + 3) * 4"     // 5 * 4 = 20
        );
        
        String result = evaluateExpressions(expressions);
        assertThat(result).isEqualTo("(x=14,y=7,z=20)");
    }
    
    @Test
    @DisplayName("Should handle all increment/decrement variants")
    void testIncrementDecrementVariants() {
        List<String> expressions = List.of(
            "a = 5",
            "b = a++",    // b=5, a=6
            "c = ++a",    // a=7, c=7
            "d = a--",    // d=7, a=6
            "e = --a"     // a=5, e=5
        );
        
        String result = evaluateExpressions(expressions);
        assertThat(result).isEqualTo("(a=5,b=5,c=7,d=7,e=5)");
    }
    
    @Test
    @DisplayName("Should handle compound assignments")
    void testCompoundAssignments() {
        List<String> expressions = List.of(
            "x = 10",
            "x += 5",     // 15
            "x *= 2",     // 30
            "x -= 10",    // 20
            "x /= 4"      // 5
        );
        
        String result = evaluateExpressions(expressions);
        assertThat(result).isEqualTo("(x=5)");
    }
    
    @Test
    @DisplayName("Should handle complex nested expressions")
    void testComplexExpressions() {
        List<String> expressions = List.of(
            "i = 1",
            "j = 2",
            "k = (i++ + ++j) * 2"  // (1 + 3) * 2 = 8
        );
        
        String result = evaluateExpressions(expressions);
        assertThat(result).isEqualTo("(i=2,j=3,k=8)");
    }
    
    @Test
    @DisplayName("Should throw error on uninitialized variables")
    void testUninitializedVariables() {
        List<String> expressions = List.of(
            "x = y + 5"  // y is not initialized, should throw error
        );
        
        assertThatThrownBy(() -> evaluateExpressions(expressions))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("not initialized");
    }
    
    @Test
    @DisplayName("Should handle sequential operations")
    void testSequentialOperations() {
        List<String> expressions = List.of(
            "x = 1",
            "x = x + 1",
            "x = x * 2",
            "x = x - 1"
        );
        
        String result = evaluateExpressions(expressions);
        // 1 -> 2 -> 4 -> 3
        assertThat(result).isEqualTo("(x=3)");
    }
    
    @Test
    @DisplayName("Should handle multiple increment in one expression")
    void testMultipleIncrements() {
        List<String> expressions = List.of(
            "i = 5",
            "j = i++ + ++i"  // 5 + 7 = 12, i becomes 7
        );
        
        String result = evaluateExpressions(expressions);
        assertThat(result).isEqualTo("(i=7,j=12)");
    }

    @Test
    @DisplayName("OperationRegistry should register and retrieve operations")
    void testOperationRegistry() {
        OperationRegistry registry = injector.getInstance(OperationRegistry.class);

        assertThat(registry.getBinary("+")).isInstanceOf(AddOperation.class);
        assertThat(registry.getBinary("-")).isInstanceOf(SubtractOperation.class);
        assertThat(registry.getBinary("*")).isInstanceOf(MultiplyOperation.class);
        assertThat(registry.getBinary("/")).isInstanceOf(DivideOperation.class);

        assertThat(registry.getPrefix("++")).isInstanceOf(PreIncrementOperation.class);
        assertThat(registry.getPostfix("++")).isInstanceOf(PostIncrementOperation.class);
    }

    @Test
    @DisplayName("OperationRegistry should throw on unknown operator")
    void testUnknownOperator() {
        OperationRegistry registry = injector.getInstance(OperationRegistry.class);

        assertThatThrownBy(() -> registry.getBinary("%"))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessageContaining("Unknown binary operator");
    }
}
