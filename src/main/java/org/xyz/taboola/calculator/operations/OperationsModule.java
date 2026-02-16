package org.xyz.taboola.calculator.operations;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Scopes;
import com.google.inject.multibindings.Multibinder;
import jakarta.inject.Singleton;

import java.util.Set;

public class OperationsModule extends AbstractModule {
    @Override
    protected void configure() {
        // Define Multibinders
        Multibinder<BinaryOperation> binaryBinder = Multibinder.newSetBinder(binder(), BinaryOperation.class);
        binaryBinder.addBinding().to(AddOperation.class).in(Scopes.SINGLETON);
        binaryBinder.addBinding().to(SubtractOperation.class).in(Scopes.SINGLETON);
        binaryBinder.addBinding().to(MultiplyOperation.class).in(Scopes.SINGLETON);
        binaryBinder.addBinding().to(DivideOperation.class).in(Scopes.SINGLETON);

        Multibinder<UnaryOperation> unaryBinder = Multibinder.newSetBinder(binder(), UnaryOperation.class);
        unaryBinder.addBinding().to(PreIncrementOperation.class).in(Scopes.SINGLETON);
        unaryBinder.addBinding().to(PostIncrementOperation.class).in(Scopes.SINGLETON);
        unaryBinder.addBinding().to(PreDecrementOperation.class).in(Scopes.SINGLETON);
        unaryBinder.addBinding().to(PostDecrementOperation.class).in(Scopes.SINGLETON);
    }

    @Provides
    @Singleton
    public OperationRegistry provideRegistry(Set<BinaryOperation> binaryOps, Set<UnaryOperation> unaryOps) {
        OperationRegistry registry = new OperationRegistryImpl();

        binaryOps.forEach(registry::registerBinary);
        unaryOps.forEach(registry::registerUnary);

        return registry;
    }
}
