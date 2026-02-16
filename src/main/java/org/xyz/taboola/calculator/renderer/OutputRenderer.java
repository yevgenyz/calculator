package org.xyz.taboola.calculator.renderer;

import jakarta.inject.Singleton;
import org.xyz.taboola.calculator.evaluator.ReadOnlyEvaluationContext;

import java.text.MessageFormat;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Renders evaluation results in the standard format: (var1=value1,var2=value2,...)
 * Variables are sorted alphabetically.
 */
@Singleton
public final class OutputRenderer implements Renderer {

    @Override
    public String render(ReadOnlyEvaluationContext context) {
        Map<String, Integer> variables = context.getAllVariables();

        return variables
                .entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> MessageFormat.format("{0}={1}", entry.getKey(), entry.getValue()))
                .collect(Collectors.joining(",", "(", ")"));
    }
}
