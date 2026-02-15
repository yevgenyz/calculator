package org.xyz.taboola.calculator.evaluator;

public interface EvaluationContext extends ReadOnlyEvaluationContext {

    /**
     * Set the value of a variable.
     */
    void setVariable(String name, int value);

    /**
     * Clear all variables.
     */
    void clear();
}
