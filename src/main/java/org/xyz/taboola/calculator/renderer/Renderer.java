package org.xyz.taboola.calculator.renderer;

import org.xyz.taboola.calculator.evaluator.ReadOnlyEvaluationContext;

/**
 * Interface for rendering evaluation results in different formats.
 */
public interface Renderer {
    /**
     * Render the evaluation context to a string representation.
     * 
     * @param context The evaluation context to render
     * @return String representation of the context
     */
    String render(ReadOnlyEvaluationContext context);
}
