package org.xyz.taboola.calculator.evaluator;

import java.util.Map;

public interface ReadOnlyEvaluationContext {
    /**
     * Get the value of a variable. Throws exception if undefined.
     *
     * @throws IllegalStateException if variable is not initialized
     */
    int getVariable(String name);

    /**
     * Get all variables as a sorted map (for consistent output).
     */
    Map<String, Integer> getAllVariables();

    /**
     * Check if a variable exists.
     */
    boolean hasVariable(String name);
}
