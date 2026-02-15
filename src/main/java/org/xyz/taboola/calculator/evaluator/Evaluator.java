package org.xyz.taboola.calculator.evaluator;

import org.xyz.taboola.calculator.parser.Expression;
import org.xyz.taboola.calculator.parser.Statement;

public interface Evaluator {
    /**
     * Evaluate a single statement.
     */
    void evaluateStatement(Statement statement, EvaluationContext context);

    /**
     * Evaluate an expression and return its value.
     */
    int evaluateExpression(Expression expression, EvaluationContext context);
}
