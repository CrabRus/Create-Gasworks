package com.crabrus.gasworks.api.gas.reaction;

import com.crabrus.gasworks.api.gas.Gas;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Реестр реакций между парами газов. Не связан с data-driven рецептами намеренно -
 * это низкоуровневый рантайм-реестр (аналог того, как в Create жёстко прошит эффект
 * "вода + лава"), но открыт для регистрации другими аддонами через {@link #register}.
 * <p>
 * Правило по умолчанию: если реакция для пары не зарегистрирована, разные газы
 * НЕ смешиваются (как chemical pipes в Mekanism) - {@code GasTank#fill} просто
 * не принимает чужой газ, пока в танке остаётся текущий.
 */
public class GasReactionRegistry {

    private static final Map<Gas, Map<Gas, GasReactionResult>> REACTIONS = new HashMap<>();

    /** Реакция симметрична: порядок a/b на исход не влияет. */
    public static void register(Gas a, Gas b, GasReactionResult result) {
        REACTIONS.computeIfAbsent(a, k -> new HashMap<>()).put(b, result);
        REACTIONS.computeIfAbsent(b, k -> new HashMap<>()).put(a, result);
    }

    public static Optional<GasReactionResult> getReaction(Gas a, Gas b) {
        if (a == b) return Optional.empty();
        Map<Gas, GasReactionResult> map = REACTIONS.get(a);
        if (map == null) return Optional.empty();
        return Optional.ofNullable(map.get(b));
    }

    public static boolean hasReaction(Gas a, Gas b) {
        return getReaction(a, b).isPresent();
    }
}
