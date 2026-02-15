package org.xyz.taboola.calculator.evaluator;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.xyz.taboola.calculator.operations.OperationRegistry;
import org.xyz.taboola.calculator.parser.Expression;
import org.xyz.taboola.calculator.parser.Statement;

/**
 * Evaluates parsed statements and expressions.
 * Separated from parsing for clean architecture.
 */
@Singleton
final class EvaluatorImpl implements Evaluator {
    private final OperationRegistry operationRegistry;

    @Inject
    EvaluatorImpl(OperationRegistry operationRegistry) {
        this.operationRegistry = operationRegistry;
    }

    @Override
    public void evaluateStatement(Statement statement, EvaluationContext context) {
        switch (statement) {
            case Statement.Assignment(String variable, Expression expression) -> {
                int value = evaluateExpression(expression, context);
                context.setVariable(variable, value);
            }
            case Statement.ExpressionStatement(Expression expression) -> {
                evaluateExpression(expression, context);
            }
        }
    }

    @Override
    public int evaluateExpression(Expression expression, EvaluationContext context) {
        return switch (expression) {
            case Expression.NumberLiteral(int value) -> value;

            case Expression.Variable(String name) -> context.getVariable(name);

            case Expression.BinaryOperation(Expression left, String operator, Expression right) -> {
                int leftValue = evaluateExpression(left, context);
                int rightValue = evaluateExpression(right, context);
                yield operationRegistry.getBinary(operator).execute(leftValue, rightValue);
            }

            case Expression.UnaryPrefix(String operator, String variable) ->
                    operationRegistry.getPrefix(operator).execute(variable, context);

            case Expression.UnaryPostfix(String variable, String operator) ->
                    operationRegistry.getPostfix(operator).execute(variable, context);

            case Expression.CompoundAssignment(String variable, String operator, Expression expr) -> {
                int currentValue = context.getVariable(variable);
                int exprValue = evaluateExpression(expr, context);
                int result = operationRegistry.getBinary(operator).execute(currentValue, exprValue);
                context.setVariable(variable, result);
                yield result;
            }
        };
    }
}
