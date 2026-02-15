package org.xyz.taboola.calculator;

import jakarta.inject.Inject;
import jakarta.inject.Provider;
import jakarta.inject.Singleton;
import org.xyz.taboola.calculator.evaluator.EvaluationContext;
import org.xyz.taboola.calculator.evaluator.Evaluator;
import org.xyz.taboola.calculator.evaluator.ReadOnlyEvaluationContext;
import org.xyz.taboola.calculator.parser.Parser;
import org.xyz.taboola.calculator.parser.Statement;

import java.util.List;

/**
 * Core business logic for evaluating calculator expressions.
 * Shared between CLI and Web interfaces.
 */
@Singleton
final class CalculatorServiceImpl implements CalculatorService {
    private final Evaluator evaluator;
    private final Provider<Parser> parserProvider;
    private final Provider<EvaluationContext> contextProvider;

    @Inject
    CalculatorServiceImpl(Provider<Parser> parserProvider,
                          Evaluator evaluator,
                          Provider<EvaluationContext> contextProvider) {
        this.evaluator = evaluator;
        this.parserProvider = parserProvider;
        this.contextProvider = contextProvider;
    }

    @Override
    public ReadOnlyEvaluationContext evaluate(List<String> expressions) {
        EvaluationContext context = contextProvider.get();

        for (String expression : expressions) {
            if (expression == null || expression.trim().isEmpty()) {
                continue;
            }

            var parser = parserProvider.get();
            List<Statement> statements = parser.parse(expression);
            for (Statement statement : statements) {
                evaluator.evaluateStatement(statement, context);
            }
        }

        return context;
    }
}
