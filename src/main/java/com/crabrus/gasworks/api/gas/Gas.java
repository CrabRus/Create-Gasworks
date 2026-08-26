package com.crabrus.gasworks.api.gas;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * Тип газа. Аналог {@code net.minecraft.world.level.material.Fluid}, но не завязан
 * на ванильный реестр жидкостей.
 * <p>
 * Важно: свойства здесь - это свойства ТИПА газа (плотность, горючесть, реестровые
 * дефолты). Температура конкретной порции газа - НЕ здесь, а в {@link GasStack},
 * так как одна и та же порция метана в трубе может быть горячее/холоднее другой
 * (актуально для интеграции с Cold Sweat).
 */
public class Gas {

    private final int color;
    private final float density;
    private final int defaultTemperature; // в Кельвинах
    private final boolean flammable;
    private final float diffusionRate;    // задел под будущую диффузию/распространение

    public Gas(Properties properties) {
        this.color = properties.color;
        this.density = properties.density;
        this.defaultTemperature = properties.defaultTemperature;
        this.flammable = properties.flammable;
        this.diffusionRate = properties.diffusionRate;
    }

    /** ARGB тинт, используется для окраски модели трубы/резервуара и bars в GUI. */
    public int getColor() {
        return color;
    }

    /** Условная плотность газа. Пригодится позже для диффузии/расслоения газов по высоте. */
    public float getDensity() {
        return density;
    }

    /** Температура по умолчанию для только что созданного GasStack этого газа, в Кельвинах. */
    public int getDefaultTemperature() {
        return defaultTemperature;
    }

    public boolean isFlammable() {
        return flammable;
    }

    /** Скорость распространения газа за пределы труб (для блока-"батареи" и утечек). */
    public float getDiffusionRate() {
        return diffusionRate;
    }

    /**
     * Локализованное имя газа. Ключ перевода строится из id газа в реестре,
     * поэтому вызывать имеет смысл только после того, как газ зарегистрирован.
     */
    public Component getDisplayName() {
        ResourceLocation id = GasWorksRegistries.GAS_REGISTRY.getKey(this);
        if (id == null) {
            return Component.literal("Unregistered Gas");
        }
        return Component.translatable("gas." + id.getNamespace() + "." + id.getPath());
    }

    public static class Properties {
        private int color = 0xFFFFFFFF;
        private float density = 1.0f;
        private int defaultTemperature = 293; // ~20°C
        private boolean flammable = false;
        private float diffusionRate = 0.5f;

        public Properties color(int color) {
            this.color = color;
            return this;
        }

        public Properties density(float density) {
            this.density = density;
            return this;
        }

        public Properties defaultTemperature(int kelvin) {
            this.defaultTemperature = kelvin;
            return this;
        }

        public Properties flammable(boolean flammable) {
            this.flammable = flammable;
            return this;
        }

        public Properties diffusionRate(float rate) {
            this.diffusionRate = rate;
            return this;
        }
    }
}
