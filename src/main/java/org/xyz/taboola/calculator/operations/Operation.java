package org.xyz.taboola.calculator.operations;

/**
 * Base interface for all operations.
 * Each operation is responsible for executing a specific operation type.
 */
public interface Operation {
    
    /**
     * Get the operator symbol this operation handles (e.g., "+", "*", "++")
     */
    String getOperator();
    
    /**
     * Get the type of operation
     */
    OperationType getType();
    
    enum OperationType {
        BINARY,     // Operations with two operands (a + b)
        UNARY       // Operations with one operand (++i, i++)
    }
}
