package org.xyz.taboola.calculator.operations;

public interface OperationRegistry {
    /**
     * Register a binary operation.
     */
    void registerBinary(BinaryOperation operation);

    /**
     * Register a unary operation.
     */
    void registerUnary(UnaryOperation operation);

    /**
     * Get a binary operation by operator symbol.
     */
    BinaryOperation getBinary(String operator);

    /**
     * Get a prefix unary operation by operator symbol.
     */
    UnaryOperation getPrefix(String operator);

    /**
     * Get a postfix unary operation by operator symbol.
     */
    UnaryOperation getPostfix(String operator);
}
