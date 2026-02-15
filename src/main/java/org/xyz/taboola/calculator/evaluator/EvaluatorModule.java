package org.xyz.taboola.calculator.evaluator;

import com.google.inject.AbstractModule;

public class EvaluatorModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(Evaluator.class).to(EvaluatorImpl.class);
        bind(EvaluationContext.class).to(EvaluationContextImpl.class);
    }
}
