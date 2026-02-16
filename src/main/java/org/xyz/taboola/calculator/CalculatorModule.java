package org.xyz.taboola.calculator;

import com.google.inject.AbstractModule;
import com.google.inject.Scopes;
import org.xyz.taboola.calculator.evaluator.EvaluatorModule;
import org.xyz.taboola.calculator.operations.OperationsModule;
import org.xyz.taboola.calculator.parser.ParserModule;
import org.xyz.taboola.calculator.renderer.OutputRenderer;
import org.xyz.taboola.calculator.renderer.Renderer;

/**
 * Guice module for dependency injection configuration.
 */
public class CalculatorModule extends AbstractModule {

    @Override
    protected void configure() {
        install(new ParserModule());
        install(new OperationsModule());
        install(new EvaluatorModule());

        bind(Renderer.class).to(OutputRenderer.class).in(Scopes.SINGLETON);
        bind(CalculatorService.class).to(CalculatorServiceImpl.class).in(Scopes.SINGLETON);
    }
}
