package org.xyz.taboola.calculator.operations;

/**
 * Subtraction operation: a - b
 */
public class SubtractOperation implements BinaryOperation {
    
    @Override
    public String getOperator() {
        return "-";
    }
    
    @Override
    public int execute(int left, int right) {
        return left - right;
    }
}
