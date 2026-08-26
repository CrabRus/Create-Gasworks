package com.crabrus.gasworks.api.gas.capability;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.capabilities.BlockCapability;

/**
 * Аналог {@code Capabilities.FluidHandler.BLOCK}, только для газов.
 * <p>
 * Использование при регистрации капабилити конкретного BlockEntity (например,
 * в вашем RegisterCapabilitiesEvent листенере):
 * <pre>{@code
 * event.registerBlockEntity(
 *     GasCapabilities.BLOCK,
 *     AllBlockEntityTypes.GAS_TANK.get(),
 *     (blockEntity, side) -> blockEntity.getGasTank()
 * );
 * }</pre>
 * А получение хендлера у соседнего блока (например, из трубы):
 * <pre>{@code
 * IGasHandler handler = level.getCapability(GasCapabilities.BLOCK, neighborPos, neighborSide);
 * }</pre>
 */
public class GasCapabilities {

    public static final BlockCapability<IGasHandler, Direction> BLOCK = BlockCapability.createSided(
            ResourceLocation.fromNamespaceAndPath("gasworks", "gas_handler"),
            IGasHandler.class
    );
}
