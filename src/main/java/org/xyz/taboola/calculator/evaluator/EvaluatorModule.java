package org.xyz.taboola.calculator.evaluator;

import com.google.inject.AbstractModule;
import com.google.inject.Scopes;

public class EvaluatorModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(Evaluator.class).to(EvaluatorImpl.class).in(Scopes.SINGLETON);
        bind(EvaluationContext.class).to(EvaluationContextImpl.class);
    }
}
