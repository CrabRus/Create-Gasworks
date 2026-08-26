package com.crabrus.gasworks.api.gas;

import com.crabrus.gasworks.api.gas.capability.IGasHandler;

import java.util.function.Predicate;

/**
 * Однослотовый резервуар газа. Аналог {@code SmartFluidTank} из Create.
 * <p>
 * По умолчанию НЕ смешивает разные газы (fill вернёт 0, если танк занят
 * другим газом) - логика реакций (взрыв/обсидиан/etc.) должна проверяться
 * ВЫШЕ, на уровне блока/трубы, через {@code GasReactionRegistry}, ДО вызова fill.
 */
public class GasTank implements IGasHandler {

    protected GasStack gas = GasStack.empty();
    protected int capacity;
    protected Predicate<Gas> validator;
    protected Runnable onContentsChanged = () -> {};

    public GasTank(int capacity) {
        this(capacity, g -> true);
    }

    public GasTank(int capacity, Predicate<Gas> validator) {
        this.capacity = capacity;
        this.validator = validator;
    }

    public GasTank onContentsChanged(Runnable callback) {
        this.onContentsChanged = callback;
        return this;
    }

    public GasStack getGas() {
        return gas;
    }

    /** Прямая установка содержимого (для загрузки NBT/data component при чтении BE). */
    public void setGas(GasStack gas) {
        this.gas = gas == null ? GasStack.empty() : gas;
        onContentsChanged.run();
    }

    public int getCapacity() {
        return capacity;
    }

    public float getFillPercentage() {
        if (capacity <= 0) return 0f;
        return gas.getAmount() / (float) capacity;
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public GasStack getGasInTank(int tank) {
        return gas;
    }

    @Override
    public int getTankCapacity(int tank) {
        return capacity;
    }

    @Override
    public boolean isGasValid(int tank, GasStack stack) {
        return stack != null && !stack.isEmpty() && validator.test(stack.getGas());
    }

    @Override
    public int fill(GasStack resource, GasAction action) {
        if (resource == null || resource.isEmpty() || !isGasValid(0, resource)) {
            return 0;
        }

        if (gas.isEmpty()) {
            int filled = Math.min(capacity, resource.getAmount());
            if (action.execute()) {
                setGas(new GasStack(resource.getGas(), filled, resource.getTemperature()));
            }
            return filled;
        }

        if (!gas.isGasEqual(resource)) {
            // Разные газы - танк сам не смешивает. Вызывающий код (труба/порт)
            // должен был проверить GasReactionRegistry ДО вызова fill.
            return 0;
        }

        int space = capacity - gas.getAmount();
        int filled = Math.min(space, resource.getAmount());
        if (filled <= 0) {
            return 0;
        }

        if (action.execute()) {
            GasStack incoming = new GasStack(resource.getGas(), filled, resource.getTemperature());
            setGas(GasStack.mix(gas, incoming));
        }
        return filled;
    }

    @Override
    public GasStack drain(GasStack resource, GasAction action) {
        if (resource == null || resource.isEmpty() || !resource.isGasEqual(gas)) {
            return GasStack.empty();
        }
        return drain(resource.getAmount(), action);
    }

    @Override
    public GasStack drain(int maxAmount, GasAction action) {
        if (gas.isEmpty() || maxAmount <= 0) {
            return GasStack.empty();
        }
        int drained = Math.min(gas.getAmount(), maxAmount);
        GasStack result = new GasStack(gas.getGas(), drained, gas.getTemperature());

        if (action.execute()) {
            gas.shrink(drained);
            if (gas.getAmount() <= 0) {
                gas = GasStack.empty();
            }
            onContentsChanged.run();
        }
        return result;
    }
}
