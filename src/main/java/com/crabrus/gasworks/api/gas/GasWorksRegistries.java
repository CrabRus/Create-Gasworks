package com.crabrus.gasworks.api.gas;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;

/**
 * Регистрирует кастомный реестр {@link Gas}, отдельный от ванильного Fluid.
 * Регистр создаётся через {@link NewRegistryEvent} на mod event bus, ДО того,
 * как AllGases.GASES.register(modEventBus) будет вызван (см. хук в главном классе мода).
 */
public class GasWorksRegistries {

    public static final ResourceKey<Registry<Gas>> GAS_REGISTRY_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath("gasworks", "gas"));

    /**
     * Заполняется в {@link #onNewRegistry(NewRegistryEvent)}, доступен после того,
     * как это событие отработает (то есть уже во время регистрации самих газов).
     */
    public static Registry<Gas> GAS_REGISTRY;

    public static void onNewRegistry(NewRegistryEvent event) {
        GAS_REGISTRY = event.create(
                new RegistryBuilder<Gas>(GAS_REGISTRY_KEY)
                        .sync(true) // синхронизируем клиенту, нужно для рендера/JEI
        );
    }
}
