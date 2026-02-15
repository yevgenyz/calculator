package org.xyz.taboola.calculator.operations;

import org.xyz.taboola.calculator.evaluator.EvaluationContext;

/**
 * Pre-increment operation: ++i
 * Increments the variable and returns the new value.
 */
public class PreIncrementOperation implements UnaryOperation {
    
    @Override
    public String getOperator() {
        return "++";
    }
    
    @Override
    public boolean isPrefix() {
        return true;
    }
    
    @Override
    public int execute(String variableName, EvaluationContext context) {
        int newValue = context.getVariable(variableName) + 1;
        context.setVariable(variableName, newValue);
        return newValue;  // Return the new value
    }
}
