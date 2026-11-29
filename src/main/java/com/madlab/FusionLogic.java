package com.madlab;

import com.madlab.blockentity.ContainmentChamberBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * PUNTO DE ENTRADA DE LA LÓGICA DE FUSIÓN (pendiente).
 *
 * El Núcleo de Fusión llama aquí cuando termina la barra de progreso.
 * Aquí se decidirá qué mob sale según la combinación de A + B y el modo
 * (útil u hostil). Por ahora no hace nada y devuelve false: los mobs quedan
 * en sus cámaras sin cambios.
 *
 * Cuando se implemente: leer chamberA.getMobTag() / chamberB.getMobTag(),
 * crear el resultado, sacar los mobs de las cámaras (takeMob()) y devolver true.
 */
public final class FusionLogic {
    private FusionLogic() {}

    public static boolean fuse(ServerLevel level, BlockPos corePos,
                               ContainmentChamberBlockEntity chamberA,
                               ContainmentChamberBlockEntity chamberB,
                               FusionMode mode) {
        // TODO: tabla de fusiones / reglas por mob.
        return false;
    }
}
