package org.xyz.taboola.calculator.parser;

/**
 * Represents an expression that can be evaluated to a value.
 * Uses sealed interfaces for type safety and exhaustive pattern matching.
 */
public sealed interface Expression {
    
    /**
     * Numeric literal (e.g., 42)
     */
    record NumberLiteral(int value) implements Expression {}
    
    /**
     * Variable reference (e.g., x, myVar)
     */
    record Variable(String name) implements Expression {}
    
    /**
     * Binary operation (e.g., a + b, x * y)
     */
    record BinaryOperation(Expression left, String operator, Expression right) implements Expression {}
    
    /**
     * Unary prefix operation (e.g., ++i, --x)
     */
    record UnaryPrefix(String operator, String variable) implements Expression {}
    
    /**
     * Unary postfix operation (e.g., i++, x--)
     */
    record UnaryPostfix(String variable, String operator) implements Expression {}
    
    /**
     * Compound assignment (e.g., x += 5, y *= 2)
     * Treated as expression for internal consistency
     */
    record CompoundAssignment(String variable, String operator, Expression expression) implements Expression {}
}
