package org.xyz.taboola.calculator.evaluator;

import java.util.HashMap;
import java.util.Map;

/**
 * Context for expression evaluation.
 * Maintains variable state during evaluation.
 */
final class EvaluationContextImpl implements EvaluationContext {
    private final Map<String, Integer> variables = new HashMap<>();

    @Override
    public int getVariable(String name) {
        if (!variables.containsKey(name)) {
            throw new IllegalStateException("Variable '" + name + "' is not initialized");
        }
        return variables.get(name);
    }

    @Override
    public void setVariable(String name, int value) {
        variables.put(name, value);
    }

    @Override
    public Map<String, Integer> getAllVariables() {
        return Map.copyOf(variables);
    }

    @Override
    public boolean hasVariable(String name) {
        return variables.containsKey(name);
    }

    @Override
    public void clear() {
        variables.clear();
    }
}
