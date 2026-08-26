package com.crabrus.gasworks.api.gas;

import net.minecraft.nbt.CompoundTag;

import java.util.Objects;

/**
 * Аналог {@code FluidStack}: конкретная порция газа определённого типа.
 * <p>
 * Температура хранится ЗДЕСЬ (per-stack), а не в {@link Gas} (per-type) -
 * это ключевое отличие от ванильной модели Fluid и то, на чём будет строиться
 * совместимость с Cold Sweat.
 */
public class GasStack {

    public static final GasStack EMPTY = new GasStack(null, 0);

    private final Gas gas;
    private int amount; // в mB, как у Create
    private float temperature; // в Кельвинах
    private CompoundTag extraData;

    public GasStack(Gas gas, int amount) {
        this(gas, amount, gas != null ? gas.getDefaultTemperature() : 0);
    }

    public GasStack(Gas gas, int amount, float temperature) {
        this.gas = gas;
        this.amount = amount;
        this.temperature = temperature;
        this.extraData = new CompoundTag();
    }

    public static GasStack empty() {
        return EMPTY;
    }

    public boolean isEmpty() {
        return gas == null || amount <= 0;
    }

    public Gas getGas() {
        return gas;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public void grow(int by) {
        this.amount += by;
    }

    public void shrink(int by) {
        this.amount = Math.max(0, this.amount - by);
    }

    public float getTemperature() {
        return temperature;
    }

    public void setTemperature(float temperature) {
        this.temperature = temperature;
    }

    /** Свободное место под доп. данные конкретной порции (примеси, изотопы и т.п. на будущее). */
    public CompoundTag getExtraData() {
        return extraData;
    }

    public boolean isGasEqual(GasStack other) {
        return other != null && this.gas == other.gas;
    }

    public GasStack copy() {
        if (isEmpty()) return EMPTY;
        GasStack copy = new GasStack(gas, amount, temperature);
        copy.extraData = this.extraData.copy();
        return copy;
    }

    /**
     * Смешивает две порции ОДНОГО типа газа, усредняя температуру взвешенно по объёму.
     * Для смешивания РАЗНЫХ газов используйте {@code GasReactionRegistry} - здесь
     * намеренно бросается исключение, чтобы не смешать несовместимые газы по ошибке.
     */
    public static GasStack mix(GasStack a, GasStack b) {
        if (a.isEmpty()) return b.copy();
        if (b.isEmpty()) return a.copy();
        if (a.getGas() != b.getGas()) {
            throw new IllegalArgumentException(
                    "Cannot mix different gases directly - route through GasReactionRegistry first");
        }
        int totalAmount = a.getAmount() + b.getAmount();
        float weightedTemp = (a.getTemperature() * a.getAmount() + b.getTemperature() * b.getAmount())
                / (float) totalAmount;
        return new GasStack(a.getGas(), totalAmount, weightedTemp);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GasStack other)) return false;
        return amount == other.amount
                && Float.compare(temperature, other.temperature) == 0
                && gas == other.gas;
    }

    @Override
    public int hashCode() {
        return Objects.hash(gas, amount, temperature);
    }

    @Override
    public String toString() {
        if (isEmpty()) return "GasStack.EMPTY";
        return amount + "mB of " + gas + " @ " + temperature + "K";
    }
}
