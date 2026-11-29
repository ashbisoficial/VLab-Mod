package com.madlab;

import net.minecraft.network.chat.Component;

/** Resultado deseado de la fusión: mob útil o mob hostil (palanca "modo" del panel). */
public enum FusionMode {
    UTIL,
    HOSTILE;

    public Component displayName() {
        return Component.translatable("mode.madlab." + name().toLowerCase());
    }
}
