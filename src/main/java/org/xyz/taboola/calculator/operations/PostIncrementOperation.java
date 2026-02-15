package org.xyz.taboola.calculator.operations;

import org.xyz.taboola.calculator.evaluator.EvaluationContext;

/**
 * Post-increment operation: i++
 * Returns the current value, then increments the variable.
 */
public class PostIncrementOperation implements UnaryOperation {
    
    @Override
    public String getOperator() {
        return "++";
    }
    
    @Override
    public boolean isPrefix() {
        return false;
    }
    
    @Override
    public int execute(String variableName, EvaluationContext context) {
        int currentValue = context.getVariable(variableName);
        context.setVariable(variableName, currentValue + 1);
        return currentValue;  // Return the old value
    }
}
