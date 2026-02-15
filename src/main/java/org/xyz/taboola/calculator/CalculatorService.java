package org.xyz.taboola.calculator;

import org.xyz.taboola.calculator.evaluator.ReadOnlyEvaluationContext;

import java.util.List;

public interface CalculatorService {
    /**
     * Evaluate a list of expressions and return the evaluation context.
     *
     * @param expressions List of expression strings to evaluate
     * @return EvaluationContext containing all variable values
     */
    ReadOnlyEvaluationContext evaluate(List<String> expressions);
}
