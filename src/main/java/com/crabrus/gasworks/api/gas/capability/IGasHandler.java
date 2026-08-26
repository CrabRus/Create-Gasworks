package com.crabrus.gasworks.api.gas.capability;

import com.crabrus.gasworks.api.gas.GasStack;

/**
 * Аналог {@code IFluidHandler}. Реализуется танками, трубами, портами -
 * всем, что должно принимать/отдавать газ через capability.
 */
public interface IGasHandler {

    int getTanks();

    GasStack getGasInTank(int tank);

    int getTankCapacity(int tank);

    boolean isGasValid(int tank, GasStack stack);

    /**
     * @return сколько mB реально было (или было бы, при SIMULATE) залито.
     */
    int fill(GasStack resource, GasAction action);

    /**
     * Слить конкретный газ (сравнение по типу газа в resource, amount - максимум).
     */
    GasStack drain(GasStack resource, GasAction action);

    /**
     * Слить до maxAmount мБ, тип газа определяется содержимым хендлера.
     */
    GasStack drain(int maxAmount, GasAction action);

    enum GasAction {
        EXECUTE,
        SIMULATE;

        public boolean simulate() {
            return this == SIMULATE;
        }

        public boolean execute() {
            return this == EXECUTE;
        }
    }
}
