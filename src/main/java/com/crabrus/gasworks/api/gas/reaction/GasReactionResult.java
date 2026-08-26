package com.crabrus.gasworks.api.gas.reaction;

import com.crabrus.gasworks.api.gas.Gas;
import net.minecraft.world.level.block.Block;

/**
 * Результат встречи двух разных газов в одном сегменте трубы/танка.
 * Аналог механики "вода + лава = обсидиан и труба ломается" из Create,
 * но обобщённый через реестр реакций вместо хардкода.
 */
public sealed interface GasReactionResult {

    /** Взрыв в точке контакта (например, горючий газ + окислитель). */
    record Explode(float power) implements GasReactionResult {}

    /**
     * Труба/блок в точке контакта заменяется на resultBlock (аналог обсидиана)
     * и перестаёт проводить газ - логику "сломать трубу" реализует сам pipe BlockEntity,
     * этот record только описывает ЧТО должно произойти.
     */
    record Solidify(Block resultBlock) implements GasReactionResult {}

    /** Газы соединяются в третий газ (например, водород + кислород -> водяной пар). */
    record Combine(Gas resultGas) implements GasReactionResult {}

    /** Воспламенение - актуально для горючих газов при контакте с источником огня/жаром. */
    record Ignite() implements GasReactionResult {}
}
