package com.madlab.structure;

import net.minecraft.util.StringRepresentable;

import java.util.Locale;

/** Tipo de pieza de una estructura grande (cada tipo tiene su modelo). */
public enum PartKind implements StringRepresentable {
    BASE,
    PILLAR,
    GLASS,
    TOP,
    GLOW,
    PORT;

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
