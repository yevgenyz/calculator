package org.xyz.taboola.calculator.operations;

import org.xyz.taboola.calculator.evaluator.EvaluationContext;

/**
 * Interface for unary operations (operations with one operand).
 */
public interface UnaryOperation extends Operation {
    
    /**
     * Execute the unary operation.
     * 
     * @param variableName The name of the variable to operate on
     * @param context The evaluation context
     * @return The result value to use in the expression
     */
    int execute(String variableName, EvaluationContext context);
    
    @Override
    default OperationType getType() {
        return OperationType.UNARY;
    }
    
    /**
     * Indicates if this is a prefix operation (++i, --i)
     */
    boolean isPrefix();
}
