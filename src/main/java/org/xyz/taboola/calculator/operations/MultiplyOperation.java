package org.xyz.taboola.calculator.operations;

/**
 * Multiplication operation: a * b
 */
public class MultiplyOperation implements BinaryOperation {
    
    @Override
    public String getOperator() {
        return "*";
    }
    
    @Override
    public int execute(int left, int right) {
        return left * right;
    }
}
