package org.xyz.taboola.calculator;

import jakarta.inject.Provider;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xyz.taboola.calculator.evaluator.EvaluationContext;
import org.xyz.taboola.calculator.evaluator.Evaluator;
import org.xyz.taboola.calculator.parser.Parser;

import java.util.List;

@Disabled
@ExtendWith(MockitoExtension.class)
class CalculatorServiceImplTest {

    @Mock
    private Evaluator evaluator;
    @Mock
    private Provider<Parser> parserProvider;
    @Mock
    private Provider<EvaluationContext> contextProvider;

    @InjectMocks
    private CalculatorServiceImpl underTest;

    @Test
    void evaluate() {
        List<String> expressions = List.of("expr1", "expr2");

        var result = underTest.evaluate(expressions);
    }
}