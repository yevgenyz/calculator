package org.xyz.taboola.calculator.operations;

/**
 * Interface for binary operations (operations with two operands).
 */
public interface BinaryOperation extends Operation {
    
    /**
     * Execute the binary operation.
     *
     * @param left  The left operand value
     * @param right The right operand value
     * @return The result of the operation
     */
    int execute(int left, int right);
    
    @Override
    default OperationType getType() {
        return OperationType.BINARY;
    }
}
