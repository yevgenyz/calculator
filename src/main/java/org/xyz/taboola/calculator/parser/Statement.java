package org.xyz.taboola.calculator.parser;

/**
 * Represents a parsed statement from the input.
 * Can be either an assignment (x = 5) or an expression statement (++i, i++).
 */
public sealed interface Statement permits Statement.Assignment, Statement.ExpressionStatement {
    
    /**
     * Assignment statement: variable = expression
     */
    record Assignment(String variable, Expression expression) implements Statement {}
    
    /**
     * Expression statement: just an expression without assignment (e.g., ++i, i++)
     */
    record ExpressionStatement(Expression expression) implements Statement {}
}
