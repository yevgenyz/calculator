package org.xyz.taboola.calculator.operations;

/**
 * Division operation: a / b
 */
public class DivideOperation implements BinaryOperation {
    
    @Override
    public String getOperator() {
        return "/";
    }
    
    @Override
    public int execute(int left, int right) {
        return left / right;
    }
}
