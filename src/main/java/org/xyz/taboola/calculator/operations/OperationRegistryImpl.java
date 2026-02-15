package org.xyz.taboola.calculator.operations;

import java.util.HashMap;
import java.util.Map;

/**
 * Registry for all operations.
 * Operations can be registered dynamically, making the system extensible.
 */
final class OperationRegistryImpl implements OperationRegistry {
    private final Map<String, BinaryOperation> binaryOperations = new HashMap<>();
    private final Map<String, UnaryOperation> prefixOperations = new HashMap<>();
    private final Map<String, UnaryOperation> postfixOperations = new HashMap<>();
    
    @Override
    public void registerBinary(BinaryOperation operation) {
        binaryOperations.put(operation.getOperator(), operation);
    }
    
    @Override
    public void registerUnary(UnaryOperation operation) {
        if (operation.isPrefix()) {
            prefixOperations.put(operation.getOperator(), operation);
        } else {
            postfixOperations.put(operation.getOperator(), operation);
        }
    }
    
    @Override
    public BinaryOperation getBinary(String operator) {
        BinaryOperation operation = binaryOperations.get(operator);
        if (operation == null) {
            throw new UnsupportedOperationException("Unknown binary operator: " + operator);
        }
        return operation;
    }
    
    @Override
    public UnaryOperation getPrefix(String operator) {
        UnaryOperation operation = prefixOperations.get(operator);
        if (operation == null) {
            throw new UnsupportedOperationException("Unknown prefix operator: " + operator);
        }
        return operation;
    }
    
    @Override
    public UnaryOperation getPostfix(String operator) {
        UnaryOperation operation = postfixOperations.get(operator);
        if (operation == null) {
            throw new UnsupportedOperationException("Unknown postfix operator: " + operator);
        }
        return operation;
    }
}
