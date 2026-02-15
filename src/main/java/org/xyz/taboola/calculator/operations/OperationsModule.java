package org.xyz.taboola.calculator.operations;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.multibindings.Multibinder;
import jakarta.inject.Singleton;

import java.util.Set;

public class OperationsModule extends AbstractModule {
    @Override
    protected void configure() {
        // Define Multibinders
        Multibinder<BinaryOperation> binaryBinder = Multibinder.newSetBinder(binder(), BinaryOperation.class);
        binaryBinder.addBinding().to(AddOperation.class);
        binaryBinder.addBinding().to(SubtractOperation.class);
        binaryBinder.addBinding().to(MultiplyOperation.class);
        binaryBinder.addBinding().to(DivideOperation.class);

        Multibinder<UnaryOperation> unaryBinder = Multibinder.newSetBinder(binder(), UnaryOperation.class);
        unaryBinder.addBinding().to(PreIncrementOperation.class);
        unaryBinder.addBinding().to(PostIncrementOperation.class);
        unaryBinder.addBinding().to(PreDecrementOperation.class);
        unaryBinder.addBinding().to(PostDecrementOperation.class);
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
