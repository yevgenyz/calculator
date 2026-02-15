package org.xyz.taboola.calculator.operations;

/**
 * Addition operation: a + b
 */
public class AddOperation implements BinaryOperation {
    
    @Override
    public String getOperator() {
        return "+";
    }
    
    @Override
    public int execute(int left, int right) {
        return left + right;
    }
}
