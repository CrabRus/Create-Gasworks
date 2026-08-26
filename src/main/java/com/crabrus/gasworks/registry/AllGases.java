package com.crabrus.gasworks.registry;

import com.crabrus.gasworks.api.gas.Gas;
import com.crabrus.gasworks.api.gas.GasWorksRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Реестр всех газов аддона. На старте - только пар (Steam), под коннектор к бойлеру Create.
 * Добавление новых газов позже - это просто ещё один DeferredHolder ниже, ничего
 * в остальной системе (труба/танк/порт) менять не придётся.
 */
public class AllGases {

    public static final DeferredRegister<Gas> GASES =
            DeferredRegister.create(GasWorksRegistries.GAS_REGISTRY_KEY, "gasworks");

    public static final DeferredHolder<Gas, Gas> STEAM = GASES.register("steam", () -> new Gas(
            new Gas.Properties()
                    .color(0xB0FFFFFF)       // полупрозрачный белый
                    .density(0.6f)           // легче воздуха - поднимается
                    .defaultTemperature(373) // 100°C в Кельвинах
                    .flammable(false)
                    .diffusionRate(0.8f)
    ));

    public static void register(IEventBus modEventBus) {
        GASES.register(modEventBus);
    }
}
